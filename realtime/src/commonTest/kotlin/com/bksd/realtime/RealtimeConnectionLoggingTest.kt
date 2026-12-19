package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.bksd.foundation.logging.Logger
import com.bksd.foundation.testing.RecordingLogSink
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeConnectionLoggingTest {
    private val sink = RecordingLogSink()
    private val logger = Logger("realtime", listOf(sink))

    @Test
    fun `every state change is logged once with the kind of fault`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            val session = transport.thenOpen()
            testConnection(transport, flowOf(true), logger = logger)
            runCurrent()
            advance(2.seconds)

            session.endWith(RealtimeFault.Closed(1008, "private-reason"))
            runCurrent()

            assertThat(sink.entries.map { it.message }).containsExactly(
                "Realtime connecting, attempt 1",
                "Realtime waiting 2s after NoConnection",
                "Realtime connecting, attempt 2",
                "Realtime connected",
                "Realtime failed with Closed(1008)",
            )
        }

    @Test
    fun `header values and frame text and close reasons and the url stay out of the log`() =
        runTest {
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            transport.thenFail(RealtimeFault.Unknown("failed for wss://example.test/socket?token=secret-query"))
            val connection =
                testConnection(
                    transport = transport,
                    gate = flowOf(true),
                    headers = { mapOf("Authorization" to "Bearer secret-token") },
                    logger = logger,
                )
            runCurrent()

            connection.send("hello-outgoing")
            session.serverSends(RealtimeFrame.Text("hello-incoming"))
            session.endWith(RealtimeFault.Closed(4001, "private-reason"))
            advance(2.seconds)

            val secrets = listOf("secret-token", "hello-outgoing", "hello-incoming", "private-reason", "secret-query")
            val leaks = sink.entries.filter { entry -> secrets.any { it in entry.message } }
            assertThat(leaks).isEmpty()
        }
}
