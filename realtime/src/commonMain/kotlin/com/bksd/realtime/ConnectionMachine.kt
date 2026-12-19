package com.bksd.realtime

import kotlin.time.Duration

internal data class Machine(
    val state: ConnectionState = ConnectionState.Idle,
    val gateOpen: Boolean = false,
    val failures: Int = 0,
    val attempts: Int = 0,
    val generation: Int = 0,
    val session: RealtimeSession? = null,
)

internal sealed interface Event {
    data class GateChanged(
        val open: Boolean,
    ) : Event

    data object RetryNow : Event

    data class Opened(
        val generation: Int,
        val session: RealtimeSession,
    ) : Event

    data class OpenFailed(
        val generation: Int,
        val fault: RealtimeFault,
    ) : Event

    data class SessionEnded(
        val generation: Int,
        val fault: RealtimeFault,
    ) : Event

    data class WaitElapsed(
        val generation: Int,
    ) : Event
}

internal sealed interface Effect {
    data class Open(
        val generation: Int,
    ) : Effect

    data class StartWait(
        val generation: Int,
        val duration: Duration,
    ) : Effect

    data object CancelPending : Effect

    data class Watch(
        val generation: Int,
        val session: RealtimeSession,
    ) : Effect

    data class Close(
        val session: RealtimeSession,
    ) : Effect
}

internal data class Step(
    val machine: Machine,
    val effects: List<Effect> = emptyList(),
)

internal fun step(
    machine: Machine,
    event: Event,
    backoff: BackoffPolicy,
): Step =
    when (event) {
        is Event.GateChanged -> if (event.open) machine.gateOpened() else machine.gateClosed()
        Event.RetryNow -> machine.retryNow()
        is Event.Opened -> machine.opened(event)
        is Event.OpenFailed -> machine.openFailed(event, backoff)
        is Event.SessionEnded -> machine.sessionEnded(event, backoff)
        is Event.WaitElapsed -> machine.waitElapsed(event)
    }

private fun Machine.gateOpened(): Step = if (gateOpen) Step(this) else copy(gateOpen = true).restart()

private fun Machine.gateClosed(): Step {
    if (!gateOpen) return Step(this)
    return Step(
        machine = Machine(generation = generation + 1),
        effects = listOf(Effect.CancelPending) + listOfNotNull(session?.let(Effect::Close)),
    )
}

private fun Machine.retryNow(): Step =
    when (state) {
        is ConnectionState.Waiting -> connect().let { it.copy(effects = listOf(Effect.CancelPending) + it.effects) }
        is ConnectionState.Failed -> restart()
        ConnectionState.Idle, is ConnectionState.Connecting, ConnectionState.Connected -> Step(this)
    }

private fun Machine.opened(event: Event.Opened): Step {
    if (event.generation != generation || state !is ConnectionState.Connecting) {
        return Step(this, listOf(Effect.Close(event.session)))
    }
    return Step(
        machine = copy(state = ConnectionState.Connected, session = event.session, failures = 0, attempts = 0),
        effects = listOf(Effect.Watch(generation, event.session)),
    )
}

private fun Machine.openFailed(
    event: Event.OpenFailed,
    backoff: BackoffPolicy,
): Step {
    if (event.generation != generation || state !is ConnectionState.Connecting) return Step(this)
    return failed(event.fault, backoff)
}

private fun Machine.sessionEnded(
    event: Event.SessionEnded,
    backoff: BackoffPolicy,
): Step {
    val ended = session
    if (event.generation != generation || ended == null) return Step(this)
    val next = copy(session = null).failed(event.fault, backoff)
    return next.copy(effects = listOf(Effect.Close(ended)) + next.effects)
}

private fun Machine.waitElapsed(event: Event.WaitElapsed): Step {
    if (event.generation != generation || state !is ConnectionState.Waiting) return Step(this)
    return connect()
}

private fun Machine.restart(): Step = copy(failures = 0, attempts = 0).connect()

private fun Machine.connect(): Step {
    val attempt = attempts + 1
    val next = generation + 1
    return Step(
        machine = copy(state = ConnectionState.Connecting(attempt), attempts = attempt, generation = next),
        effects = listOf(Effect.Open(next)),
    )
}

private fun Machine.failed(
    fault: RealtimeFault,
    backoff: BackoffPolicy,
): Step {
    val next = generation + 1
    if (!fault.isRetried) return Step(copy(state = ConnectionState.Failed(fault), generation = next))
    val failuresInARow = failures + 1
    val wait = backoff.delayFor(failuresInARow)
    return Step(
        machine = copy(state = ConnectionState.Waiting(wait, fault), failures = failuresInARow, generation = next),
        effects = listOf(Effect.StartWait(next, wait)),
    )
}
