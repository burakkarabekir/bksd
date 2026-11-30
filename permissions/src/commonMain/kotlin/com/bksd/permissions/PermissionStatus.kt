package com.bksd.permissions

import androidx.compose.runtime.Immutable

/** Whether a permission is granted, and if not, whether the system can still prompt for it. */
@Immutable
public sealed interface PermissionStatus {
    public data object Granted : PermissionStatus

    /** Not granted. With [canRequest] false the system will not prompt again; only settings can grant it. */
    public data class NotGranted(
        public val canRequest: Boolean,
    ) : PermissionStatus
}
