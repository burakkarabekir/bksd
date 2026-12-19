package com.bksd.realtime.testing

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.realtime.ConnectionState
import com.bksd.realtime.RealtimeConnection
import com.bksd.realtime.RealtimeFault
import com.bksd.realtime.RealtimeFrame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * A [RealtimeConnection] for tests that connects to nothing. The test sets the state, pushes
 * incoming frames and reads what was sent. Not thread-safe; intended for single-threaded tests.
 */
public class FakeRealtimeConnection(
    initialState: ConnectionState = ConnectionState.Idle,
) : RealtimeConnection {
    private val currentState = MutableStateFlow(initialState)
    private val pushed = MutableSharedFlow<RealtimeFrame>()
    private val recorded = mutableListOf<RealtimeFrame>()

    override val state: StateFlow<ConnectionState> = currentState.asStateFlow()

    override val incoming: Flow<RealtimeFrame> = pushed.asSharedFlow()

    /** Every frame accepted by [send], in order. */
    public val sent: List<RealtimeFrame> get() = recorded.toList()

    /** How many times [retryNow] was called. */
    public var retryNowCalls: Int = 0
        private set

    /** When set, [send] in [ConnectionState.Connected] returns this fault and records nothing. */
    public var sendFault: RealtimeFault? = null

    /** Moves the connection to [state]. */
    public fun setState(state: ConnectionState) {
        currentState.value = state
    }

    /** Delivers [frame] to the collectors of [incoming]; suspends until they have it. */
    public suspend fun receive(frame: RealtimeFrame) {
        pushed.emit(frame)
    }

    /**
     * As the real connection: [RealtimeFault.NotConnected] unless the state is
     * [ConnectionState.Connected]; otherwise [sendFault] if set, or success after recording [frame].
     */
    override suspend fun send(frame: RealtimeFrame): EmptyOutcome<RealtimeFault> {
        if (currentState.value != ConnectionState.Connected) return Outcome.Failure(RealtimeFault.NotConnected)
        sendFault?.let { return Outcome.Failure(it) }
        recorded += frame
        return Outcome.Success(Unit)
    }

    override fun retryNow() {
        retryNowCalls++
    }
}
