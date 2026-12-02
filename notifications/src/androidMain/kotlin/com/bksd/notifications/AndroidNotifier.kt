package com.bksd.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.bksd.foundation.Outcome
import kotlin.time.Duration

/** A [Notifier] posting on [channel] with [smallIcon] (a drawable resource id). */
public fun notifier(
    context: Context,
    channel: NotificationChannelSpec,
    smallIcon: Int,
): Notifier = AndroidNotifier(context.applicationContext, channel, smallIcon)

internal class AndroidNotifier(
    private val context: Context,
    private val channel: NotificationChannelSpec,
    private val smallIcon: Int,
) : Notifier {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val alarms = context.getSystemService(AlarmManager::class.java)

    override suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault> =
        whenPermitted { NotificationPoster.post(context, notification, channel.id, smallIcon) }

    override suspend fun schedule(
        notification: LocalNotification,
        after: Duration,
    ): Outcome<Unit, NotificationFault> =
        whenPermitted {
            alarms.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + after.inWholeMilliseconds,
                scheduledIntent(notification.id) { intent ->
                    intent
                        .putExtra(ScheduledNotificationReceiver.EXTRA_TITLE, notification.title)
                        .putExtra(ScheduledNotificationReceiver.EXTRA_BODY, notification.body)
                        .putExtra(ScheduledNotificationReceiver.EXTRA_DEEP_LINK, notification.deepLink)
                        .putExtra(ScheduledNotificationReceiver.EXTRA_CHANNEL, channel.id)
                        .putExtra(ScheduledNotificationReceiver.EXTRA_ICON, smallIcon)
                        .putExtra(
                            ScheduledNotificationReceiver.EXTRA_ACTION_IDS,
                            notification.actions.map { it.id }.toTypedArray(),
                        ).putExtra(
                            ScheduledNotificationReceiver.EXTRA_ACTION_TITLES,
                            notification.actions.map { it.title }.toTypedArray(),
                        )
                },
            )
        }

    override fun cancel(id: String) {
        alarms.cancel(scheduledIntent(id))
        manager.cancel(id.hashCode())
    }

    private inline fun whenPermitted(action: () -> Unit): Outcome<Unit, NotificationFault> {
        if (!manager.areNotificationsEnabled()) return Outcome.Failure(NotificationFault.NotPermitted)
        manager.createNotificationChannel(
            NotificationChannel(channel.id, channel.name, NotificationManager.IMPORTANCE_DEFAULT),
        )
        return try {
            action()
            Outcome.Success(Unit)
        } catch (e: SecurityException) {
            Outcome.Failure(NotificationFault.Unavailable(e.message))
        }
    }

    private fun scheduledIntent(
        id: String,
        extras: (Intent) -> Intent = { it },
    ): PendingIntent {
        val intent =
            extras(
                Intent(
                    context,
                    ScheduledNotificationReceiver::class.java,
                ).putExtra(ScheduledNotificationReceiver.EXTRA_ID, id),
            )
        return PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
