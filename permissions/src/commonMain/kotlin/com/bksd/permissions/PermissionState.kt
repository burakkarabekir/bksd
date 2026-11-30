package com.bksd.permissions

import androidx.compose.runtime.Stable

/** One permission's observable status and the actions that change it. */
@Stable
public interface PermissionState {
    public val permission: Permission

    /** The current status; re-read whenever the app resumes. */
    public val status: PermissionStatus

    /** Shows the system prompt when the status is requestable; otherwise does nothing. */
    public fun request()

    /** Opens the app's page in the system settings. */
    public fun openSettings()
}
