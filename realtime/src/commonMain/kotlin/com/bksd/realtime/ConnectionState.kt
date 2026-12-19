package com.bksd.realtime

import kotlin.time.Duration

/**
 * Where a [RealtimeConnection] is in its life. Exactly one state holds at a time and only the
 * connection changes it.
 */
public sealed interface ConnectionState {
    /** Not connected and not trying: the gate is closed, or the connection's scope has ended. */
    public data object Idle : ConnectionState

    /**
     * Opening the socket. [attempt] is 1 for the first try after the gate opened, after
     * [RealtimeConnection.retryNow] or after a connection that had opened; each failure in a
     * row adds one.
     */
    public data class Connecting(
        public val attempt: Int,
    ) : ConnectionState

    /** The socket is open: frames arrive and [RealtimeConnection.send] can succeed. */
    public data object Connected : ConnectionState

    /**
     * The last attempt or connection ended with [cause], a fault worth retrying. The next
     * attempt starts [retryIn] after this state was entered; the value does not count down.
     */
    public data class Waiting(
        public val retryIn: Duration,
        public val cause: RealtimeFault,
    ) : ConnectionState

    /**
     * Stopped on [fault], which retrying cannot fix. The connection stays here until
     * [RealtimeConnection.retryNow] is called or the gate closes and reopens.
     */
    public data class Failed(
        public val fault: RealtimeFault,
    ) : ConnectionState
}
