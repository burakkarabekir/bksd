package com.bksd.realtime

import com.bksd.foundation.Fault

/**
 * Why a connection is not open, or why a frame was not sent. Whether a fault is retried is
 * decided from the fault alone, the same way on Android and iOS.
 */
public sealed interface RealtimeFault : Fault {
    /** [RealtimeConnection.send] was called while the state was not [ConnectionState.Connected]. */
    public data object NotConnected : RealtimeFault

    /** The socket was open but the frame could not be written. */
    public data object SendFailed : RealtimeFault

    /** The server refused the handshake with 401. Not retried. */
    public data object Unauthorized : RealtimeFault

    /**
     * The server refused the handshake with any other status, which the platforms do not
     * report. Retried.
     */
    public data object Rejected : RealtimeFault

    /** The server could not be reached, or the connection dropped without a close frame. Retried. */
    public data object NoConnection : RealtimeFault

    /** The server did not answer in time. Retried. */
    public data object Timeout : RealtimeFault

    /**
     * The server ended the connection with close [code] and [reason]. Not retried for 1002, 1003,
     * 1007, 1008, 1009 and 1010, which say the client is at fault; retried for every other code,
     * including the application's own 4000 to 4999.
     */
    public data class Closed(
        public val code: Short,
        public val reason: String?,
    ) : RealtimeFault

    /** Anything unmapped, with the underlying [message] when there is one. Not retried. */
    public data class Unknown(
        public val message: String?,
    ) : RealtimeFault
}

private val clientFaultCloseCodes: Set<Short> = setOf(1002, 1003, 1007, 1008, 1009, 1010)

internal val RealtimeFault.isRetried: Boolean
    get() =
        when (this) {
            RealtimeFault.NoConnection, RealtimeFault.Timeout, RealtimeFault.Rejected -> true

            is RealtimeFault.Closed -> code !in clientFaultCloseCodes

            RealtimeFault.Unauthorized,
            is RealtimeFault.Unknown,
            RealtimeFault.NotConnected,
            RealtimeFault.SendFailed,
            -> false
        }
