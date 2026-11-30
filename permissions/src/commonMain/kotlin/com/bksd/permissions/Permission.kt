package com.bksd.permissions

import androidx.compose.runtime.Immutable

/** A runtime permission bksd can read and request on both platforms. */
@Immutable
public sealed interface Permission {
    /** Posting notifications: `POST_NOTIFICATIONS` from Android 13, notification authorization on iOS. */
    public data object Notifications : Permission

    /** The camera: `CAMERA` on Android, video capture authorization on iOS. */
    public data object Camera : Permission
}
