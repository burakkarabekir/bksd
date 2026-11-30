package com.bksd.notifications

/** A notification to show: a later one with the same [id] replaces it. Tapping opens [deepLink], or the app. */
public data class LocalNotification(
    public val id: String,
    public val title: String,
    public val body: String,
    public val deepLink: String? = null,
)
