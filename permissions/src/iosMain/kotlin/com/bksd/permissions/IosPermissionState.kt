package com.bksd.permissions

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Stable
internal class IosPermissionState(
    override val permission: Permission,
    private val scope: CoroutineScope,
) : PermissionState {
    var onResult: (PermissionStatus) -> Unit = {}

    override var status: PermissionStatus by mutableStateOf(PermissionStatus.NotGranted(canRequest = true))
        private set

    fun refresh() {
        scope.launch { status = readStatus() }
    }

    override fun request() {
        val current = status
        if (current !is PermissionStatus.NotGranted || !current.canRequest) return
        scope.launch {
            requestAccess()
            status = readStatus()
            onResult(status)
        }
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    private suspend fun readStatus(): PermissionStatus =
        iosStatus(
            when (permission) {
                Permission.Camera -> cameraAuthorization()
                Permission.Notifications -> notificationAuthorization()
            },
        )

    private suspend fun requestAccess() {
        when (permission) {
            Permission.Camera -> {
                suspendCoroutine { continuation ->
                    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { _ -> continuation.resume(Unit) }
                }
            }

            Permission.Notifications -> {
                suspendCoroutine { continuation ->
                    UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
                        UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
                    ) { _, _ -> continuation.resume(Unit) }
                }
            }
        }
    }

    private fun cameraAuthorization(): IosAuthorization =
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> IosAuthorization.Authorized
            AVAuthorizationStatusNotDetermined -> IosAuthorization.NotDetermined
            AVAuthorizationStatusDenied -> IosAuthorization.Denied
            else -> IosAuthorization.Restricted
        }

    private suspend fun notificationAuthorization(): IosAuthorization =
        suspendCoroutine { continuation ->
            val center = UNUserNotificationCenter.currentNotificationCenter()
            center.getNotificationSettingsWithCompletionHandler { settings ->
                val authorization =
                    when (settings?.authorizationStatus) {
                        UNAuthorizationStatusAuthorized -> IosAuthorization.Authorized
                        UNAuthorizationStatusProvisional -> IosAuthorization.Provisional
                        UNAuthorizationStatusEphemeral -> IosAuthorization.Ephemeral
                        UNAuthorizationStatusDenied -> IosAuthorization.Denied
                        UNAuthorizationStatusNotDetermined -> IosAuthorization.NotDetermined
                        else -> IosAuthorization.Restricted
                    }
                continuation.resume(authorization)
            }
        }
}
