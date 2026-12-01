package com.bksd.notifications

/** Where this installation stands with the push service. */
public sealed interface PushRegistration {
    /** No token has arrived yet. */
    public data object None : PushRegistration

    /** The push service issued [token]; send it to the backend that addresses this device. */
    public data class Registered(
        public val token: String,
    ) : PushRegistration

    /** The push service refused to register; [message] is its wording when it has one. */
    public data class Failed(
        public val message: String?,
    ) : PushRegistration
}
