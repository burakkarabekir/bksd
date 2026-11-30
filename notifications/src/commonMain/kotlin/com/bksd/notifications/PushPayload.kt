package com.bksd.notifications

/**
 * The data keys bksd reads from a push payload. Send them in an FCM data message (and pass
 * the data to [pushNotification]) or as top-level APNs custom keys (taps route through
 * `installNotificationHandling`).
 */
public object PushPayload {
    public const val TITLE: String = "title"
    public const val BODY: String = "body"
    public const val DEEP_LINK: String = "deep_link"
    public const val ID: String = "id"
}

/** Converts push [data] to a notification, or null without a title or body. */
public fun pushNotification(data: Map<String, String>): LocalNotification? {
    val title = data[PushPayload.TITLE]?.takeIf { it.isNotBlank() } ?: return null
    val body = data[PushPayload.BODY]?.takeIf { it.isNotBlank() } ?: return null
    val deepLink = data[PushPayload.DEEP_LINK]?.takeIf { it.isNotBlank() }
    val id =
        data[PushPayload.ID]?.takeIf { it.isNotBlank() } ?: "push:${(title + body + deepLink.orEmpty()).hashCode()}"
    return LocalNotification(id = id, title = title, body = body, deepLink = deepLink)
}
