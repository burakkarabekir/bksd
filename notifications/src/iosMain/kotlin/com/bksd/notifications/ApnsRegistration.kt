package com.bksd.notifications

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSThread
import platform.UIKit.UIApplication
import platform.UIKit.registerForRemoteNotifications
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

private const val HEX_RADIX = 16
private const val BYTE_MASK = 0xFF
private const val HEX_WIDTH = 2

/**
 * Asks APNs for a device token. The result arrives in the app delegate:
 * forward `didRegisterForRemoteNotificationsWithDeviceToken` to [onApnsToken] and
 * `didFailToRegisterForRemoteNotificationsWithError` to
 * [PushMessaging.onRegistrationFailed]. Needs the Push Notifications capability; asking
 * does not need the user's notification permission. Safe to call from any thread.
 */
@Suppress("UnusedReceiverParameter")
public fun PushMessaging.registerWithApns() {
    if (NSThread.isMainThread) {
        UIApplication.sharedApplication.registerForRemoteNotifications()
    } else {
        dispatch_async(dispatch_get_main_queue()) { UIApplication.sharedApplication.registerForRemoteNotifications() }
    }
}

/** Records the APNs [deviceToken] as its lowercase hex string, the form push backends expect. */
public fun PushMessaging.onApnsToken(deviceToken: NSData) {
    onNewToken(apnsTokenString(deviceToken.toByteArray()))
}

internal fun apnsTokenString(bytes: ByteArray): String =
    bytes.joinToString(separator = "") { byte ->
        (byte.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(HEX_WIDTH, '0')
    }

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val bytes = ByteArray(size)
    if (size > 0) bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), this.bytes, length) }
    return bytes
}
