package com.bksd.network

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.bksd.foundation.Outcome
import com.bksd.foundation.getOrNull
import com.bksd.foundation.logging.LogLevel
import com.bksd.foundation.logging.Logger
import com.bksd.foundation.testing.RecordingLogSink
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test

@Serializable
private data class Pong(
    val ok: Boolean,
)

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

private fun engineFactoryOf(engine: MockEngine): HttpClientEngineFactory<HttpClientEngineConfig> =
    object : HttpClientEngineFactory<HttpClientEngineConfig> {
        override fun create(block: HttpClientEngineConfig.() -> Unit): HttpClientEngine = engine
    }

class HttpClientFactoryTest {
    @Test
    fun `relative requests resolve against the base url`() =
        runTest {
            var requestedUrl: String? = null
            val engine =
                MockEngine { request ->
                    requestedUrl = request.url.toString()
                    respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders)
                }
            val http = httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/")
            safeCall<Pong> { http.get("products") }
            assertThat(requestedUrl).isEqualTo("https://api.example.com/products")
        }

    @Test
    fun `configure hatch applies on top of defaults`() =
        runTest {
            var header: String? = null
            val engine =
                MockEngine { request ->
                    header = request.headers["X-Test"]
                    respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders)
                }
            val http =
                httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/") {
                    defaultRequest { headers.append("X-Test", "1") }
                }
            safeCall<Pong> { http.get("ping") }
            assertThat(header).isEqualTo("1")
        }

    @Test
    fun `bearer token attaches and refresh replays once on 401`() =
        runTest {
            var refreshes = 0
            val provider =
                object : AuthTokenProvider {
                    override suspend fun accessToken(): String? = "old-token"

                    override suspend fun refreshToken(): String? {
                        refreshes += 1
                        return "new-token"
                    }
                }
            val engine =
                MockEngine { request ->
                    when (request.headers[HttpHeaders.Authorization]) {
                        "Bearer new-token" -> respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders)
                        else -> respond("""{"code":"expired"}""", HttpStatusCode.Unauthorized, jsonHeaders)
                    }
                }
            val http =
                httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/", tokenProvider = provider)
            val result = safeCall<Pong> { http.get("me") }
            assertThat(result.getOrNull()).isEqualTo(Pong(ok = true))
            assertThat(refreshes).isEqualTo(1)
        }

    @Test
    fun `second 401 surfaces Unauthorized`() =
        runTest {
            val provider =
                object : AuthTokenProvider {
                    override suspend fun accessToken(): String? = "old-token"

                    override suspend fun refreshToken(): String? = "still-bad"
                }
            val engine =
                MockEngine { respond("""{"code":"expired"}""", HttpStatusCode.Unauthorized, jsonHeaders) }
            val http =
                httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/", tokenProvider = provider)
            val result = safeCall<Pong> { http.get("me") }
            assertThat(result).isEqualTo(Outcome.Failure(NetworkFault.Unauthorized("expired")))
        }

    @Test
    fun `get retries twice on 503 then succeeds`() =
        runTest {
            var calls = 0
            val engine =
                MockEngine {
                    calls += 1
                    if (calls < 3) {
                        respond("", HttpStatusCode.ServiceUnavailable, jsonHeaders)
                    } else {
                        respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders)
                    }
                }
            val http = httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/")
            val result = safeCall<Pong> { http.get("flaky") }
            assertThat(result.getOrNull()).isEqualTo(Pong(ok = true))
            assertThat(calls).isEqualTo(3)
        }

    @Test
    fun `post never retries`() =
        runTest {
            var calls = 0
            val engine =
                MockEngine {
                    calls += 1
                    respond("", HttpStatusCode.ServiceUnavailable, jsonHeaders)
                }
            val http = httpClient(engineFactoryOf(engine), baseUrl = "https://api.example.com/")
            val result = safeCall<Pong> { http.post("create") }
            assertThat(result).isEqualTo(Outcome.Failure(NetworkFault.Server(503, null)))
            assertThat(calls).isEqualTo(1)
        }

    @Test
    fun `authorization header never reaches the log`() =
        runTest {
            val sink = RecordingLogSink()
            val provider =
                object : AuthTokenProvider {
                    override suspend fun accessToken(): String? = "super-secret-token"

                    override suspend fun refreshToken(): String? = null
                }
            val engine = MockEngine { respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders) }
            val http =
                httpClient(
                    engineFactoryOf(engine),
                    baseUrl = "https://api.example.com/",
                    tokenProvider = provider,
                    logger = Logger(tag = "net", sinks = listOf(sink)),
                )
            safeCall<Pong> { http.get("me") }

            assertThat(sink.entries.isEmpty()).isFalse()
            val leaked = sink.entries.firstOrNull { it.message.contains("super-secret-token") }
            assertThat(leaked).isNull()
            assertThat(sink.entries.first().level).isEqualTo(LogLevel.INFO)
        }
}
