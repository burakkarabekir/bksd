package com.bksd.realtime

import app.cash.turbine.test
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.bytestring.ByteString
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeConnectionFramesTest {
    private val notConnected: EmptyOutcome<RealtimeFault> = Outcome.Failure(RealtimeFault.NotConnected)

    private fun TestScope.collectSlowly(
        connection: RealtimeConnection,
        perFrame: kotlin.time.Duration = kotlin.time.Duration.ZERO,
    ): List<RealtimeFrame> {
        val received = mutableListOf<RealtimeFrame>()
        backgroundScope.launch(StandardTestDispatcher(testScheduler)) {
            connection.incoming.collect {
                delay(perFrame)
                received += it
            }
        }
        return received
    }

    @Test
    fun `send while connected writes the frame and succeeds`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            val result = connection.send(RealtimeFrame.Binary(ByteString(1, 2, 3)))

            assertThat(result).isEqualTo(Outcome.Success(Unit))
            assertThat(session.sent).containsExactly(RealtimeFrame.Binary(ByteString(1, 2, 3)))
        }

    @Test
    fun `sending text writes a text frame`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            val result = connection.send("hello")

            assertThat(result).isEqualTo(Outcome.Success(Unit))
            assertThat(session.sent).containsExactly(RealtimeFrame.Text("hello"))
        }

    @Test
    fun `send while idle answers not connected`() =
        runTest {
            val connection = testConnection(ScriptedTransport(), flowOf(false))
            runCurrent()

            assertThat(connection.send("hello")).isEqualTo(notConnected)
        }

    @Test
    fun `send while connecting answers not connected`() =
        runTest {
            val transport = ScriptedTransport().apply { thenHang() }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            assertThat(connection.send("hello")).isEqualTo(notConnected)
        }

    @Test
    fun `send while waiting answers not connected`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            assertThat(connection.send("hello")).isEqualTo(notConnected)
        }

    @Test
    fun `send while failed answers not connected`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.Unauthorized) }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            assertThat(connection.send("hello")).isEqualTo(notConnected)
        }

    @Test
    fun `send after the gate closed answers not connected and writes nothing`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val gate = MutableStateFlow(true)
            val connection = testConnection(transport, gate)
            runCurrent()
            gate.value = false
            runCurrent()

            assertThat(connection.send("hello")).isEqualTo(notConnected)
            assertThat(session.sent).isEmpty()
        }

    @Test
    fun `a failed write answers send failed and leaves the state alone`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen().apply { writeFails = true }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            val result = connection.send("hello")

            assertThat(result).isEqualTo(Outcome.Failure(RealtimeFault.SendFailed))
            assertThat(connection.state.value).isEqualTo(ConnectionState.Connected)
        }

    @Test
    fun `cancelling the caller cancels the send`() =
        runTest {
            val transport = ScriptedTransport()
            transport.thenOpen().apply { writeHangs = true }
            val connection = testConnection(transport, flowOf(true))
            runCurrent()
            var result: EmptyOutcome<RealtimeFault>? = null
            val sending = launch { result = connection.send("hello") }
            runCurrent()

            sending.cancel()
            runCurrent()

            assertThat(sending.isCancelled).isTrue()
            assertThat(result).isNull()
        }

    @Test
    fun `text and binary frames arrive in order`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.incoming.test {
                session.serverSends(RealtimeFrame.Text("first"))
                session.serverSends(RealtimeFrame.Binary(ByteString(9, 8, 7)))
                session.serverSends(RealtimeFrame.Text("third"))
                runCurrent()
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("first"))
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Binary(ByteString(9, 8, 7)))
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("third"))
                expectNoEvents()
            }
        }

    @Test
    fun `frames from a new socket arrive on the same stream`() =
        runTest {
            val transport = ScriptedTransport()
            val first = transport.thenOpen()
            val second = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.incoming.test {
                first.serverSends(RealtimeFrame.Text("before"))
                first.endWith(RealtimeFault.NoConnection)
                advance(2.seconds)
                second.serverSends(RealtimeFrame.Text("after"))
                runCurrent()
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("before"))
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("after"))
                expectNoEvents()
            }
        }

    @Test
    fun `frames that arrived before the socket ended are delivered before the state changes`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            transport.thenHang()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            connection.incoming.test {
                session.serverSends(RealtimeFrame.Text("last words"))
                session.endWith(RealtimeFault.Closed(1001, null))
                runCurrent()
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("last words"))
                expectNoEvents()
            }
            assertThat(connection.state.value)
                .isEqualTo(ConnectionState.Waiting(2.seconds, RealtimeFault.Closed(1001, null)))
        }

    @Test
    fun `frames are not replayed to a later observer`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()
            session.serverSends(RealtimeFrame.Text("missed"))
            runCurrent()

            connection.incoming.test {
                session.serverSends(RealtimeFrame.Text("seen"))
                runCurrent()
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("seen"))
                expectNoEvents()
            }
        }

    @Test
    fun `the default buffer holds frames back and loses none of 150`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            val received = collectSlowly(connection, perFrame = 10.milliseconds)
            runCurrent()
            val frames = List(150) { RealtimeFrame.Text("frame-$it") }

            frames.forEach(session::serverSends)
            advance(2.seconds)

            assertThat(received).isEqualTo(frames)
        }

    @Test
    fun `dropping the oldest keeps the newest frames`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection =
                testConnection(
                    transport = transport,
                    gate = flowOf(true),
                    incomingCapacity = 2,
                    onIncomingOverflow = BufferOverflow.DROP_OLDEST,
                )
            val received = collectSlowly(connection)
            runCurrent()

            repeat(5) { session.serverSends(RealtimeFrame.Text("frame-$it")) }
            runCurrent()

            assertThat(received).containsExactly(RealtimeFrame.Text("frame-3"), RealtimeFrame.Text("frame-4"))
        }

    @Test
    fun `dropping the latest keeps the oldest frames`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val connection =
                testConnection(
                    transport = transport,
                    gate = flowOf(true),
                    incomingCapacity = 2,
                    onIncomingOverflow = BufferOverflow.DROP_LATEST,
                )
            val received = collectSlowly(connection)
            runCurrent()

            repeat(5) { session.serverSends(RealtimeFrame.Text("frame-$it")) }
            runCurrent()

            assertThat(received).containsExactly(RealtimeFrame.Text("frame-0"), RealtimeFrame.Text("frame-1"))
        }

    @Test
    fun `a buffer capacity below 1 is refused`() =
        runTest {
            assertFailure { testConnection(ScriptedTransport(), flowOf(true), incomingCapacity = 0) }
                .isInstanceOf<IllegalArgumentException>()
        }
}
