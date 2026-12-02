package com.bksd.notifications

/** A button on a notification. Tapping it calls the app's [NotificationActionHandler] in the background. */
public data class NotificationAction(
    public val id: String,
    public val title: String,
)
