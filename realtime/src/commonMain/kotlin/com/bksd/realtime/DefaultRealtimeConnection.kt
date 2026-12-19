package com.bksd.realtime

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.foundation.logging.Logger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class DefaultRealtimeConnection(
    private val transport: RealtimeTransport,
    private val url: String,
    private val headers: suspend () -> Map<String, String>,
    private val backoff: BackoffPolicy,
    private val logger: Logger?,
    incomingCapacity: Int,
    onIncomingOverflow: BufferOverflow,
) : RealtimeConnection {
    private val machine = MutableStateFlow(Machine())
    private val publishedState = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
    private val receivedFrames =
        MutableSharedFlow<RealtimeFrame>(
            extraBufferCapacity = incomingCapacity,
            onBufferOverflow = onIncomingOverflow,
        )
    private val events = Channel<Event>(Channel.UNLIMITED)
    private val watchers = mutableMapOf<RealtimeSession, Job>()
    private var pending: Job? = null

    override val state: StateFlow<ConnectionState> = publishedState.asStateFlow()

    override val incoming: Flow<RealtimeFrame> = receivedFrames.asSharedFlow()

    fun start(
        scope: CoroutineScope,
        gate: Flow<Boolean>,
        dispatcher: CoroutineDispatcher,
    ) {
        scope
            .launch(dispatcher) {
                try {
                    launch { gate.distinctUntilChanged().collect { events.send(Event.GateChanged(it)) } }
                    for (event in events) handle(event)
                } finally {
                    shutDown()
                }
            }.invokeOnCompletion { events.close() }
    }

    override suspend fun send(frame: RealtimeFrame): EmptyOutcome<RealtimeFault> {
        val session = machine.value.session ?: return Outcome.Failure(RealtimeFault.NotConnected)
        return if (session.send(frame)) Outcome.Success(Unit) else Outcome.Failure(RealtimeFault.SendFailed)
    }

    override fun retryNow() {
        events.trySend(Event.RetryNow)
    }

    private fun CoroutineScope.handle(event: Event) {
        val before = machine.value
        val step = step(before, event, backoff)
        publish(step.machine, changed = step.machine.state != before.state)
        step.effects.forEach { run(it) }
    }

    private fun publish(
        next: Machine,
        changed: Boolean,
    ) {
        machine.value = next
        if (!changed) return
        publishedState.value = next.state
        logger?.logState(next.state)
    }

    private fun CoroutineScope.run(effect: Effect) {
        when (effect) {
            is Effect.Open -> pending = launch { attempt(effect.generation) }
            is Effect.StartWait -> pending = launch { waitFor(effect) }
            Effect.CancelPending -> cancelPending()
            is Effect.Watch -> watchers[effect.session] = launch { watch(effect) }
            is Effect.Close -> close(effect.session)
        }
    }

    private suspend fun attempt(generation: Int) {
        val event =
            when (val outcome = transport.open(url, headers())) {
                is Outcome.Success -> Event.Opened(generation, outcome.value)
                is Outcome.Failure -> Event.OpenFailed(generation, outcome.error)
            }
        val delivered = events.trySend(event).isSuccess
        if (!delivered && event is Event.Opened) withContext(NonCancellable) { event.session.close() }
    }

    private suspend fun waitFor(wait: Effect.StartWait) {
        delay(wait.duration)
        events.trySend(Event.WaitElapsed(wait.generation))
    }

    private suspend fun watch(watch: Effect.Watch) {
        for (frame in watch.session.frames) receivedFrames.emit(frame)
        events.trySend(Event.SessionEnded(watch.generation, watch.session.awaitEnd()))
    }

    private fun cancelPending() {
        pending?.cancel()
        pending = null
    }

    private fun CoroutineScope.close(session: RealtimeSession) {
        watchers.remove(session)?.cancel()
        launch(start = CoroutineStart.UNDISPATCHED) { withContext(NonCancellable) { session.close() } }
    }

    private suspend fun shutDown() {
        val open = machine.value.session
        publish(Machine(), changed = machine.value.state != ConnectionState.Idle)
        events.close()
        withContext(NonCancellable) {
            open?.close()
            for (event in events) if (event is Event.Opened) event.session.close()
        }
    }
}

private fun Logger.logState(state: ConnectionState) {
    when (state) {
        ConnectionState.Idle -> info { "Realtime idle" }
        is ConnectionState.Connecting -> info { "Realtime connecting, attempt ${state.attempt}" }
        ConnectionState.Connected -> info { "Realtime connected" }
        is ConnectionState.Waiting -> info { "Realtime waiting ${state.retryIn} after ${state.cause.kind}" }
        is ConnectionState.Failed -> warn { "Realtime failed with ${state.fault.kind}" }
    }
}

private val RealtimeFault.kind: String
    get() =
        when (this) {
            is RealtimeFault.Closed -> "Closed($code)"
            is RealtimeFault.Unknown -> "Unknown"
            else -> toString()
        }
