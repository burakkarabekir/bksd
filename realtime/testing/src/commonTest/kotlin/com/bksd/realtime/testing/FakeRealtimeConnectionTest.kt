package com.bksd.realtime.testing

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import com.bksd.realtime.ConnectionState
import com.bksd.realtime.RealtimeFault
import com.bksd.realtime.RealtimeFrame
import com.bksd.realtime.send
import kotlinx.coroutines.test.runTest
import kotlinx.io.bytestring.ByteString
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

class FakeRealtimeConnectionTest {
    @Test
    fun `starts idle unless told otherwise`() {
        assertThat(FakeRealtimeConnection().state.value).isEqualTo(ConnectionState.Idle)
        assertThat(FakeRealtimeConnection(ConnectionState.Connected).state.value).isEqualTo(ConnectionState.Connected)
    }

    @Test
    fun `setting the state is observed in order`() =
        runTest {
            val fake = FakeRealtimeConnection()
            val waiting = ConnectionState.Waiting(2.seconds, RealtimeFault.NoConnection)

            fake.state.test {
                assertThat(awaitItem()).isEqualTo(ConnectionState.Idle)
                fake.setState(ConnectionState.Connecting(1))
                assertThat(awaitItem()).isEqualTo(ConnectionState.Connecting(1))
                fake.setState(waiting)
                assertThat(awaitItem()).isEqualTo(waiting)
                expectNoEvents()
            }
        }

    @Test
    fun `sends while connected are recorded in order`() =
        runTest {
            val fake = FakeRealtimeConnection(ConnectionState.Connected)

            val first = fake.send("one")
            val second = fake.send(RealtimeFrame.Binary(ByteString(1, 2)))

            assertThat(first).isEqualTo(Outcome.Success(Unit))
            assertThat(second).isEqualTo(Outcome.Success(Unit))
            assertThat(fake.sent).containsExactly(RealtimeFrame.Text("one"), RealtimeFrame.Binary(ByteString(1, 2)))
        }

    @Test
    fun `a send while idle answers not connected and records nothing`() =
        runTest {
            val fake = FakeRealtimeConnection()

            val result = fake.send("one")

            assertThat(result).isEqualTo(Outcome.Failure(RealtimeFault.NotConnected))
            assertThat(fake.sent).isEmpty()
        }

    @Test
    fun `a send in any state but connected answers not connected`() =
        runTest {
            val states =
                listOf(
                    ConnectionState.Connecting(1),
                    ConnectionState.Waiting(2.seconds, RealtimeFault.Timeout),
                    ConnectionState.Failed(RealtimeFault.Unauthorized),
                )

            states.forEach { state ->
                val result = FakeRealtimeConnection(state).send("one")

                assertThat(result, name = "$state").isEqualTo(Outcome.Failure(RealtimeFault.NotConnected))
            }
        }

    @Test
    fun `a chosen send fault is returned and nothing is recorded`() =
        runTest {
            val fake = FakeRealtimeConnection(ConnectionState.Connected)
            fake.sendFault = RealtimeFault.SendFailed

            val result = fake.send("one")

            assertThat(result).isEqualTo(Outcome.Failure(RealtimeFault.SendFailed))
            assertThat(fake.sent).isEmpty()
        }

    @Test
    fun `clearing the send fault lets sends succeed again`() =
        runTest {
            val fake = FakeRealtimeConnection(ConnectionState.Connected)
            fake.sendFault = RealtimeFault.SendFailed
            fake.send("lost")

            fake.sendFault = null
            fake.send("kept")

            assertThat(fake.sent).containsExactly(RealtimeFrame.Text("kept"))
        }

    @Test
    fun `a pushed frame reaches whoever observes incoming`() =
        runTest {
            val fake = FakeRealtimeConnection()

            fake.incoming.test {
                fake.receive(RealtimeFrame.Text("hello"))
                fake.receive(RealtimeFrame.Binary(ByteString(7)))
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Text("hello"))
                assertThat(awaitItem()).isEqualTo(RealtimeFrame.Binary(ByteString(7)))
                expectNoEvents()
            }
        }

    @Test
    fun `a frame pushed with nobody observing is not replayed`() =
        runTest {
            val fake = FakeRealtimeConnection()
            fake.receive(RealtimeFrame.Text("missed"))

            fake.incoming.test {
                expectNoEvents()
            }
        }

    @Test
    fun `requests for an attempt are counted and change nothing`() {
        val fake = FakeRealtimeConnection(ConnectionState.Failed(RealtimeFault.Unauthorized))

        fake.retryNow()
        fake.retryNow()

        assertThat(fake.retryNowCalls).isEqualTo(2)
        assertThat(fake.state.value).isEqualTo(ConnectionState.Failed(RealtimeFault.Unauthorized))
    }
}
