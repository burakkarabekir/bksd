package com.bksd.realtime

import com.bksd.foundation.Outcome
import com.bksd.foundation.logging.Logger
import com.bksd.foundation.testing.TestDispatcherProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.time.Duration

internal const val TEST_URL = "wss://example.test/socket?token=secret-query"

internal class FakeSession : RealtimeSession {
    private val serverFrames = Channel<RealtimeFrame>(Channel.UNLIMITED)
    private val end = CompletableDeferred<RealtimeFault>()
    private val recorded = mutableListOf<RealtimeFrame>()

    val sent: List<RealtimeFrame> get() = recorded
    var writeFails = false
    var writeHangs = false
    var closed = false
        private set

    override val frames: ReceiveChannel<RealtimeFrame> get() = serverFrames

    fun serverSends(frame: RealtimeFrame) {
        serverFrames.trySend(frame)
    }

    fun endWith(fault: RealtimeFault) {
        serverFrames.close()
        end.complete(fault)
    }

    override suspend fun send(frame: RealtimeFrame): Boolean {
        if (writeHangs) awaitCancellation()
        if (writeFails) return false
        recorded += frame
        return true
    }

    override suspend fun awaitEnd(): RealtimeFault = end.await()

    override suspend fun close() {
        closed = true
        serverFrames.close()
    }
}

internal class ScriptedTransport : RealtimeTransport {
    class Call(
        val url: String,
        val headers: Map<String, String>,
    )

    private val script = ArrayDeque<suspend () -> Outcome<RealtimeSession, RealtimeFault>>()
    private val recorded = mutableListOf<Call>()
    private var afterScript: (suspend () -> Outcome<RealtimeSession, RealtimeFault>)? = null

    val calls: List<Call> get() = recorded

    fun thenOpen(session: FakeSession = FakeSession()): FakeSession {
        script += { Outcome.Success(session) }
        return session
    }

    fun thenFail(fault: RealtimeFault) {
        script += { Outcome.Failure(fault) }
    }

    fun thenHang() {
        script += { awaitCancellation() }
    }

    fun then(result: suspend () -> Outcome<RealtimeSession, RealtimeFault>) {
        script += result
    }

    fun failForever(fault: RealtimeFault) {
        afterScript = { Outcome.Failure(fault) }
    }

    override suspend fun open(
        url: String,
        headers: Map<String, String>,
    ): Outcome<RealtimeSession, RealtimeFault> {
        recorded += Call(url, headers)
        val next = script.removeFirstOrNull() ?: afterScript ?: error("No scripted result for attempt ${recorded.size}")
        return next()
    }
}

internal fun TestScope.testConnection(
    transport: RealtimeTransport,
    gate: Flow<Boolean>,
    scope: CoroutineScope = backgroundScope,
    headers: suspend () -> Map<String, String> = { emptyMap() },
    backoff: BackoffPolicy = exponentialBackoff(jitter = 0.0),
    incomingCapacity: Int = 100,
    onIncomingOverflow: BufferOverflow = BufferOverflow.SUSPEND,
    logger: Logger? = null,
): RealtimeConnection =
    realtimeConnection(
        transport = transport,
        url = TEST_URL,
        gate = gate,
        scope = scope,
        headers = headers,
        backoff = backoff,
        incomingCapacity = incomingCapacity,
        onIncomingOverflow = onIncomingOverflow,
        dispatcherProvider = TestDispatcherProvider(StandardTestDispatcher(testScheduler)),
        logger = logger,
    )

@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.advance(duration: Duration) {
    advanceTimeBy(duration)
    runCurrent()
}
