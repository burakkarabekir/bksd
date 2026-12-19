package com.bksd.realtime

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bksd.foundation.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeConnectionStateTest {
    @Test
    fun `gate opening connects with attempt 1 and reports connected`() =
        runTest {
            val transport = ScriptedTransport().apply { thenOpen() }
            val gate = MutableStateFlow(false)
            val connection = testConnection(transport, gate)

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Idle)
                gate.value = true
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connected)
                expectNoEvents()
            }
            assertThat(transport.calls.single().url).isEqualTo(TEST_URL)
        }

    @Test
    fun `gate closing while connected closes the socket and goes idle`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate)
            runCurrent()

            gate.value = false
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(session.closed).isTrue()
        }

    @Test
    fun `gate closing while waiting abandons the wait and makes no attempt`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate)
            runCurrent()

            gate.value = false
            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `gate closing while connecting abandons the attempt`() =
        runTest {
            val transport = ScriptedTransport().apply { thenHang() }
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate)
            runCurrent()

            gate.value = false
            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `a socket that opens after the gate closed is closed again`() =
        runTest {
            val session = FakeSession()
            val transport =
                ScriptedTransport().apply {
                    then {
                        withContext(NonCancellable) { delay(1.seconds) }
                        Outcome.Success(session)
                    }
                }
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate)
            runCurrent()

            gate.value = false
            advance(1.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(session.closed).isTrue()
        }

    @Test
    fun `gate reopening during a long wait starts attempt 1 at once`() =
        runTest {
            val transport = ScriptedTransport().apply { failForever(RealtimeFault.NoConnection) }
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate, backoff = { 30.seconds })
            runCurrent()
            transport.thenHang()

            gate.value = false
            advance(1.seconds)
            gate.value = true
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connecting(1))
            assertThat(transport.calls).hasSize(2)
            assertThat(currentTime).isEqualTo(1_000)
        }

    @Test
    fun `a gate that reports open twice does not restart the connection`() =
        runTest {
            val transport = ScriptedTransport().apply { thenOpen() }
            val connection = testConnection(transport, flowOf(true, true))

            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connected)
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `six failures in a row wait 2 then 4 then 8 then 16 then 30 and 30 seconds`() =
        runTest {
            val transport = ScriptedTransport().apply { failForever(RealtimeFault.NoConnection) }
            val connection = testConnection(transport, flowOf(true))
            val waits = listOf(2, 4, 8, 16, 30, 30).map { it.seconds }

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Idle)
                runCurrent()
                waits.forEachIndexed { index, wait ->
                    assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(index + 1))
                    assertThat(awaitItem()).isEqualTo(ConnectionState.Waiting(wait, RealtimeFault.NoConnection))
                    advance(wait - 1.milliseconds)
                    expectNoEvents()
                    advance(1.milliseconds)
                }
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(7))
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `an app's own policy decides every wait`() =
        runTest {
            val transport = ScriptedTransport().apply { failForever(RealtimeFault.Timeout) }
            val connection = testConnection(transport, flowOf(true), backoff = { 1.seconds })
            runCurrent()

            advance(3.seconds)

            assertThat(transport.calls).hasSize(4)
            assertThat(connection.state.value).isEqualTo(ConnectionState.Waiting(1.seconds, RealtimeFault.Timeout))
        }

    @Test
    fun `a drop after failures and a healthy session waits the first delay and numbers the attempt 1`() =
        runTest {
            val transport = ScriptedTransport()
            transport.thenFail(RealtimeFault.NoConnection)
            transport.thenFail(RealtimeFault.NoConnection)
            val session = transport.thenOpen()
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()
            advance(2.seconds)
            advance(4.seconds)

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connected)
                session.endWith(RealtimeFault.NoConnection)
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Waiting(2.seconds, RealtimeFault.NoConnection))
                advance(2.seconds)
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                expectNoEvents()
            }
        }

    @Test
    fun `an unauthorized handshake ends in failed and is never retried`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.Unauthorized) }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            advance(120.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Failed(RealtimeFault.Unauthorized))
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `an unclassified failure ends in failed and is never retried`() =
        runTest {
            val fault = RealtimeFault.Unknown("boom")
            val transport = ScriptedTransport().apply { thenFail(fault) }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            advance(120.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Failed(fault))
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `a policy close code ends in failed and is never retried`() =
        runTest {
            val fault = RealtimeFault.Closed(1008, "policy")
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            session.endWith(fault)
            advance(120.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Failed(fault))
            assertThat(transport.calls).hasSize(1)
            assertThat(session.closed).isTrue()
        }

    @Test
    fun `a refused handshake other than 401 waits and is retried`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.Rejected) }
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true))

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Idle)
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Waiting(2.seconds, RealtimeFault.Rejected))
                advance(2.seconds)
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(2))
                expectNoEvents()
            }
        }

    @Test
    fun `a timeout waits and is retried`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.Timeout) }
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Waiting(2.seconds, RealtimeFault.Timeout))
            advance(2.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connecting(2))
        }

    @Test
    fun `an application close code waits and is retried`() =
        runTest {
            val fault = RealtimeFault.Closed(4001, "session moved")
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            session.endWith(fault)
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Waiting(2.seconds, fault))
            advance(2.seconds)
            assertThat(transport.calls).hasSize(2)
        }

    @Test
    fun `a clean server close leaves connected and is retried`() =
        runTest {
            val fault = RealtimeFault.Closed(1000, null)
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Idle)
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connected)
                session.endWith(fault)
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Waiting(2.seconds, fault))
                advance(2.seconds)
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connected)
                expectNoEvents()
            }
        }

    @Test
    fun `headers are requested once per attempt and the second attempt carries the new token`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            transport.thenOpen()
            var requests = 0
            testConnection(
                transport = transport,
                gate = flowOf(true),
                headers = { mapOf("Authorization" to "Bearer token-${++requests}") },
            )
            runCurrent()

            advance(2.seconds)

            assertThat(requests).isEqualTo(2)
            assertThat(transport.calls.map { it.headers }).containsExactly(
                mapOf("Authorization" to "Bearer token-1"),
                mapOf("Authorization" to "Bearer token-2"),
            )
        }

    @Test
    fun `retry now skips the rest of a wait`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true), backoff = { 30.seconds })
            runCurrent()
            advance(5.seconds)

            connection.retryNow()
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connecting(2))
            assertThat(currentTime).isEqualTo(5_000)
            advance(60.seconds)
            assertThat(transport.calls).hasSize(2)
        }

    @Test
    fun `retry now leaves the failed state with attempt 1`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.Unauthorized) }
            transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Failed(RealtimeFault.Unauthorized))
                connection.retryNow()
                runCurrent()
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connected)
                expectNoEvents()
            }
        }

    @Test
    fun `retry now does nothing while the gate is closed`() =
        runTest {
            val transport = ScriptedTransport()
            val connection = testConnection(transport, flowOf(false))
            runCurrent()

            connection.retryNow()
            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(0)
        }

    @Test
    fun `retry now does nothing while connecting`() =
        runTest {
            val transport = ScriptedTransport().apply { thenHang() }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.retryNow()
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connecting(1))
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `retry now does nothing while connected`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.retryNow()
            runCurrent()

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connected)
            assertThat(session.closed).isFalse()
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `cancelling the scope while connected closes the socket and never reconnects`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val gate = MutableStateFlow(true)
            val scope = CoroutineScope(Job())
            val connection = testConnection(transport, gate, scope = scope)
            runCurrent()

            scope.cancel()
            runCurrent()
            gate.value = false
            gate.value = true
            connection.retryNow()
            advance(120.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(session.closed).isTrue()
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `cancelling the scope while waiting makes no further attempt`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            val scope = CoroutineScope(Job())
            val connection = testConnection(transport, flowOf(true), scope = scope)
            runCurrent()

            scope.cancel()
            advance(120.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `a connection created in a cancelled scope stays idle`() =
        runTest {
            val transport = ScriptedTransport()
            val scope = CoroutineScope(Job()).apply { cancel() }
            val connection = testConnection(transport, flowOf(true), scope = scope)

            connection.retryNow()
            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(0)
        }
}
