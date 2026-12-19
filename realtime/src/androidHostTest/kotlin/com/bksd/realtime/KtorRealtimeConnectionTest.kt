package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.io.bytestring.ByteString
import java.net.ServerSocket
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

class KtorRealtimeConnectionTest {
    private val server = LocalServer()
    private val client = HttpClient(OkHttp)
    private val scope = CoroutineScope(SupervisorJob())
    private val wait = 30.seconds

    @AfterTest
    fun tearDown() {
        scope.cancel()
        client.close()
        server.close()
    }

    private fun connect(
        path: String,
        httpClient: HttpClient = client,
        port: Int = server.port,
        gate: Flow<Boolean> = flowOf(true),
        headers: suspend () -> Map<String, String> = { emptyMap() },
    ): RealtimeConnection =
        realtimeConnection(
            httpClient = httpClient,
            url = "ws://127.0.0.1:$port/$path",
            gate = gate,
            scope = scope,
            headers = headers,
            backoff = { wait },
        )

    private suspend fun RealtimeConnection.awaitState(matches: (ConnectionState) -> Boolean): ConnectionState =
        withTimeout(10.seconds) { state.first(matches) }

    private suspend fun RealtimeConnection.awaitSettled(): ConnectionState =
        awaitState { it is ConnectionState.Waiting || it is ConnectionState.Failed || it is ConnectionState.Connected }

    @Test
    fun `a handshake refused with 401 fails as unauthorized`() =
        runBlocking {
            val connection = connect("status/401")

            assertThat(connection.awaitSettled()).isEqualTo(ConnectionState.Failed(RealtimeFault.Unauthorized))
        }

    @Test
    fun `a handshake refused with 403 waits as rejected`() =
        runBlocking {
            val connection = connect("status/403")

            assertThat(connection.awaitSettled()).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.Rejected))
        }

    @Test
    fun `a handshake refused with 503 waits as rejected`() =
        runBlocking {
            val connection = connect("status/503")

            assertThat(connection.awaitSettled()).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.Rejected))
        }

    @Test
    fun `a closed port waits as no connection`() =
        runBlocking {
            val closedPort = ServerSocket(0).use { it.localPort }

            val connection = connect("echo", port = closedPort)

            assertThat(connection.awaitSettled()).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.NoConnection))
        }

    @Test
    fun `a client that retries requests makes one handshake request per attempt`() =
        runBlocking {
            val retrying =
                HttpClient(OkHttp) {
                    install(HttpRequestRetry) {
                        retryOnExceptionOrServerErrors(maxRetries = 2)
                        constantDelay(millis = 1, randomizationMs = 1)
                    }
                }
            retrying.get("http://127.0.0.1:${server.port}/status/503")
            val plainRequests = server.requests.size

            connect("status/503", httpClient = retrying).awaitSettled()

            assertThat(plainRequests).isEqualTo(3)
            assertThat(server.requests).hasSize(plainRequests + 1)
            retrying.close()
        }

    @Test
    fun `the caller's client still answers after the connection's scope ends`() =
        runBlocking {
            val connection = connect("echo")
            connection.awaitState { it == ConnectionState.Connected }

            scope.coroutineContext.job.cancelAndJoin()
            val response = client.get("http://127.0.0.1:${server.port}/status/200")

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
        }

    @Test
    fun `a text frame makes the round trip through an echo server`() =
        runBlocking {
            val connection = connect("echo")
            connection.awaitState { it == ConnectionState.Connected }
            val echoed =
                async(start = CoroutineStart.UNDISPATCHED) { withTimeout(10.seconds) { connection.incoming.first() } }

            val sent = connection.send("hello")

            assertThat(sent).isEqualTo(Outcome.Success(Unit))
            assertThat(echoed.await()).isEqualTo(RealtimeFrame.Text("hello"))
        }

    @Test
    fun `a binary frame makes the round trip through an echo server`() =
        runBlocking {
            val frame = RealtimeFrame.Binary(ByteString(0, 1, 2, -1))
            val connection = connect("echo")
            connection.awaitState { it == ConnectionState.Connected }
            val echoed =
                async(start = CoroutineStart.UNDISPATCHED) { withTimeout(10.seconds) { connection.incoming.first() } }

            connection.send(frame)

            assertThat(echoed.await()).isEqualTo(frame)
        }

    @Test
    fun `the headers of the attempt reach the server`() =
        runBlocking {
            val connection = connect("echo", headers = { mapOf("Authorization" to "Bearer test-token") })

            connection.awaitState { it == ConnectionState.Connected }

            assertThat(server.requests.single().headers["authorization"]).isEqualTo("Bearer test-token")
        }

    @Test
    fun `a server close with a policy code fails with that code and reason`() =
        runBlocking {
            val connection = connect("close/1008")

            val settled = connection.awaitState { it is ConnectionState.Waiting || it is ConnectionState.Failed }

            assertThat(settled).isEqualTo(ConnectionState.Failed(RealtimeFault.Closed(1008, "bye")))
        }

    @Test
    fun `a server close with an application code waits with that code and reason`() =
        runBlocking {
            val connection = connect("close/4001")

            val settled = connection.awaitState { it is ConnectionState.Waiting || it is ConnectionState.Failed }

            assertThat(settled).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.Closed(4001, "bye")))
        }

    @Test
    fun `a clean server close waits with code 1000`() =
        runBlocking {
            val connection = connect("close/1000")

            val settled = connection.awaitState { it is ConnectionState.Waiting || it is ConnectionState.Failed }

            assertThat(settled).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.Closed(1000, "bye")))
        }

    @Test
    fun `a socket dropped without a close frame waits as no connection`() =
        runBlocking {
            val connection = connect("drop")

            val settled = connection.awaitState { it is ConnectionState.Waiting || it is ConnectionState.Failed }

            assertThat(settled).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.NoConnection))
        }

    @Test
    fun `closing the gate sends a normal close to the server`() =
        runBlocking {
            val gate = MutableStateFlow(true)
            val connection = connect("echo", gate = gate)
            connection.awaitState { it == ConnectionState.Connected }

            gate.value = false

            assertThat(connection.awaitState { it == ConnectionState.Idle }).isEqualTo(ConnectionState.Idle)
            assertThat(server.awaitClientCloseCode()).isEqualTo(1000)
        }
}
