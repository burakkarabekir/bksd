package com.bksd.notifications

import platform.Foundation.NSThread
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationDefaultActionIdentifier
import platform.UserNotifications.UNNotificationDismissActionIdentifier
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private var installedDelegate: NotificationDelegate? = null

/**
 * Makes bksd the notification center's delegate: banners show while the app is in the
 * foreground, and a tap on a notification carrying `deep_link` calls [onDeepLink] on the
 * main thread. Taps on action buttons go to the handler set with [onNotificationAction]. Call once at startup, before the first notification can be tapped.
 */
public fun installNotificationHandling(onDeepLink: (String) -> Unit) {
    val delegate = NotificationDelegate(onDeepLink)
    installedDelegate = delegate
    UNUserNotificationCenter.currentNotificationCenter().delegate = delegate
}

private class NotificationDelegate(
    private val onDeepLink: (String) -> Unit,
) : NSObject(),
    UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList or
                UNNotificationPresentationOptionSound,
        )
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val request = didReceiveNotificationResponse.notification.request
        val actionId = didReceiveNotificationResponse.actionIdentifier
        if (actionId != UNNotificationDefaultActionIdentifier && actionId != UNNotificationDismissActionIdentifier) {
            NotificationActionDispatcher.dispatch(request.identifier, actionId) { withCompletionHandler() }
            return
        }
        val content = request.content
        val link = content.userInfo[PushPayload.DEEP_LINK] as? String
        if (link != null) {
            if (NSThread.isMainThread) {
                onDeepLink(
                    link,
                )
            } else {
                dispatch_async(dispatch_get_main_queue()) { onDeepLink(link) }
            }
        }
        withCompletionHandler()
    }
}
