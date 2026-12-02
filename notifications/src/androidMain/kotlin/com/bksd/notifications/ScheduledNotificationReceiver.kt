package com.bksd.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

internal class ScheduledNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val notification =
            LocalNotification(
                id = intent.getStringExtra(EXTRA_ID) ?: return,
                title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
                body = intent.getStringExtra(EXTRA_BODY).orEmpty(),
                deepLink = intent.getStringExtra(EXTRA_DEEP_LINK),
                actions =
                    actionsFrom(
                        intent.getStringArrayExtra(EXTRA_ACTION_IDS),
                        intent.getStringArrayExtra(EXTRA_ACTION_TITLES),
                    ),
            )
        val channelId = intent.getStringExtra(EXTRA_CHANNEL) ?: return
        NotificationPoster.post(context, notification, channelId, intent.getIntExtra(EXTRA_ICON, 0))
    }

    companion object {
        const val EXTRA_ID = "com.bksd.notifications.ID"
        const val EXTRA_TITLE = "com.bksd.notifications.TITLE"
        const val EXTRA_BODY = "com.bksd.notifications.BODY"
        const val EXTRA_DEEP_LINK = "com.bksd.notifications.DEEP_LINK"
        const val EXTRA_CHANNEL = "com.bksd.notifications.CHANNEL"
        const val EXTRA_ICON = "com.bksd.notifications.ICON"
        const val EXTRA_ACTION_IDS = "com.bksd.notifications.ACTION_IDS"
        const val EXTRA_ACTION_TITLES = "com.bksd.notifications.ACTION_TITLES"
    }
}
