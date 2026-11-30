package com.bksd.notifications

/** The Android channel bksd posts on; [name] is shown in the system settings, so it is the app's wording. */
public data class NotificationChannelSpec(
    public val id: String,
    public val name: String,
)
