package com.bksd.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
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
        val builder =
            Notification
                .Builder(context, channelId)
                .setSmallIcon(smallIcon)
                .setContentTitle(notification.title)
                .setContentText(notification.body)
                .setContentIntent(content)
                .setAutoCancel(true)
        notification.actions.forEach { action ->
            val tapped =
                PendingIntent.getBroadcast(
                    context,
                    "${notification.id}/${action.id}".hashCode(),
                    Intent(context, NotificationActionReceiver::class.java)
                        .putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notification.id)
                        .putExtra(NotificationActionReceiver.EXTRA_ACTION_ID, action.id),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            builder.addAction(Notification.Action.Builder(null as Icon?, action.title, tapped).build())
        }
        context
            .getSystemService(NotificationManager::class.java)
            .notify(notification.id.hashCode(), builder.build())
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
