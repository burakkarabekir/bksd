package com.bksd.network

import com.bksd.foundation.Fault

/**
 * Network failures as values. Status faults carry the error body's
 * machine-readable code when the body provides one; message text never
 * decides the fault.
 */
public sealed interface NetworkFault : Fault {
    /** The request never reached the server. */
    public data object NoConnection : NetworkFault

    /** The request or connection timed out. */
    public data object Timeout : NetworkFault

    /** 401 after any refresh attempt. */
    public data class Unauthorized(
        public val code: String?,
    ) : NetworkFault

    /** 403. */
    public data class Forbidden(
        public val code: String?,
    ) : NetworkFault

    /** 404. */
    public data class NotFound(
        public val code: String?,
    ) : NetworkFault

    /** Any other 4xx, carrying its [status]. */
    public data class Client(
        public val status: Int,
        public val code: String?,
    ) : NetworkFault

    /** Any 5xx, carrying its [status]. */
    public data class Server(
        public val status: Int,
        public val code: String?,
    ) : NetworkFault

    /** A 2xx body that could not be parsed as the expected type. */
    public data object Serialization : NetworkFault

    /** Anything unmapped, with the underlying [message] when there is one. */
    public data class Unknown(
        public val message: String?,
    ) : NetworkFault
}
