package com.bksd.notifications

import com.bksd.foundation.Outcome
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNNotificationTrigger
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.time.Duration

private const val MINIMUM_DELAY_SECONDS = 1.0

/** A [Notifier] on the app's `UNUserNotificationCenter`. */
public fun notifier(): Notifier = IosNotifier()

internal class IosNotifier : Notifier {
    private val center: UNUserNotificationCenter get() = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault> =
        add(notification, trigger = null)

    override suspend fun schedule(
        notification: LocalNotification,
        after: Duration,
    ): Outcome<Unit, NotificationFault> {
        val seconds = maxOf(after.inWholeMilliseconds / 1000.0, MINIMUM_DELAY_SECONDS)
        return add(notification, UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false))
    }

    override fun cancel(id: String) {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(id))
        center.removeDeliveredNotificationsWithIdentifiers(listOf(id))
    }

    private suspend fun add(
        notification: LocalNotification,
        trigger: UNNotificationTrigger?,
    ): Outcome<Unit, NotificationFault> {
        if (!authorized()) return Outcome.Failure(NotificationFault.NotPermitted)
        val content =
            UNMutableNotificationContent().apply {
                setTitle(notification.title)
                setBody(notification.body)
                setSound(UNNotificationSound.defaultSound)
                notification.deepLink?.let { link -> setUserInfo(mapOf(PushPayload.DEEP_LINK to link)) }
            }
        val request = UNNotificationRequest.requestWithIdentifier(notification.id, content, trigger)
        return suspendCoroutine { continuation ->
            center.addNotificationRequest(request) { error ->
                continuation.resume(
                    if (error ==
                        null
                    ) {
                        Outcome.Success(Unit)
                    } else {
                        Outcome.Failure(NotificationFault.Unavailable(error.localizedDescription))
                    },
                )
            }
        }
    }

    private suspend fun authorized(): Boolean =
        suspendCoroutine { continuation ->
            center.getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                continuation.resume(
                    status == UNAuthorizationStatusAuthorized ||
                        status == UNAuthorizationStatusProvisional ||
                        status == UNAuthorizationStatusEphemeral,
                )
            }
        }
}
