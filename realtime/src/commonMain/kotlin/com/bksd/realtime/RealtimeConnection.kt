package com.bksd.realtime

import com.bksd.foundation.EmptyOutcome
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * One WebSocket connection that opens while its gate is open and reconnects by itself.
 * Created by [realtimeConnection]. Safe to use from any thread.
 */
public interface RealtimeConnection {
    /** The current state. Starts as [ConnectionState.Idle]; never completes. */
    public val state: StateFlow<ConnectionState>

    /**
     * The frames the server sends, in arrival order, across reconnects. Hot: frames go to the
     * collectors present when they arrive and are not replayed. Never completes and never
     * throws; faults are reported through [state].
     */
    public val incoming: Flow<RealtimeFrame>

    /**
     * Sends [frame]. Returns [RealtimeFault.NotConnected] when the state is not
     * [ConnectionState.Connected] and [RealtimeFault.SendFailed] when the write fails; never
     * throws for either. A failed send does not change [state] by itself: a broken socket is
     * noticed by the connection and retried. Cancellation is rethrown, and a cancelled send may
     * or may not have reached the server.
     */
    public suspend fun send(frame: RealtimeFrame): EmptyOutcome<RealtimeFault>

    /**
     * Asks for an attempt now. In [ConnectionState.Waiting] the rest of the wait is skipped; in
     * [ConnectionState.Failed] a new attempt starts with the attempt count back at 1. Does
     * nothing in any other state, including while the gate is closed. Returns at once.
     */
    public fun retryNow()
}

/** Sends [text] as a [RealtimeFrame.Text]; see [RealtimeConnection.send]. */
public suspend fun RealtimeConnection.send(text: String): EmptyOutcome<RealtimeFault> = send(RealtimeFrame.Text(text))
