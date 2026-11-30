package com.bksd.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri

internal object NotificationPoster {
    fun post(
        context: Context,
        notification: LocalNotification,
        channelId: String,
        smallIcon: Int,
    ) {
        val content =
            PendingIntent.getActivity(
                context,
                notification.id.hashCode(),
                tapIntent(context, notification),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        val built =
            Notification
                .Builder(context, channelId)
                .setSmallIcon(smallIcon)
                .setContentTitle(notification.title)
                .setContentText(notification.body)
                .setContentIntent(content)
                .setAutoCancel(true)
                .build()
        context.getSystemService(NotificationManager::class.java).notify(notification.id.hashCode(), built)
    }

    private fun tapIntent(
        context: Context,
        notification: LocalNotification,
    ): Intent {
        val intent =
            notification.deepLink?.let { link ->
                Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(context.packageName)
            }
                ?: requireNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
