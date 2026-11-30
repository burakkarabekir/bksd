package com.bksd.notifications

import com.bksd.foundation.Fault

/** Why a notification could not be posted or scheduled. */
public sealed interface NotificationFault : Fault {
    /** The user has not allowed notifications; request them through `:permissions`. */
    public data object NotPermitted : NotificationFault

    /** The platform rejected the request. */
    public data class Unavailable(
        public val message: String?,
    ) : NotificationFault
}
