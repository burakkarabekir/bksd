package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.bksd.foundation.Outcome
import com.bksd.notifications.LocalNotification
import com.bksd.notifications.NotificationAction
import com.bksd.notifications.NotificationFault
import com.bksd.permissions.Permission
import com.bksd.permissions.rememberPermissionState
import com.bksd.state.Session
import com.bksd.state.SessionKey
import com.bksd.state.ThemeModeKey
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val TEST_NOTIFICATION_IDLE = "Schedules a notification that opens a product"

private val testNotification =
    LocalNotification(
        id = "sample-test",
        title = "Red Nail Polish is back",
        body = "Tap to see the product",
        deepLink = "bksd://product/5",
        actions = listOf(NotificationAction(id = "seen", title = "Mark seen")),
    )

@Composable
internal fun SettingsRoot(
    dependencies: SampleDependencies,
    onOpenCatalog: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogOut: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenRealtime: () -> Unit,
) {
    val stateStore = dependencies.stateStore
    val camera = rememberPermissionState(Permission.Camera)
    val notifications = rememberPermissionState(Permission.Notifications)
    val scope = rememberCoroutineScope()
    var testNotificationLabel by remember { mutableStateOf(TEST_NOTIFICATION_IDLE) }
    val themeMode by stateStore[ThemeModeKey]
    val session by stateStore[SessionKey]
    val entitlements by dependencies.entitlements.active.collectAsState()
    SettingsScreen(
        userName = (session as? Session.LoggedIn)?.userId.orEmpty(),
        themeMode = themeMode,
        onThemeModeChange = { stateStore[ThemeModeKey] = it },
        cameraStatus = camera.status,
        onCameraAccess = { camera.requestOrOpenSettings() },
        notificationsStatus = notifications.status,
        onNotificationsAccess = { notifications.requestOrOpenSettings() },
        testNotificationLabel = testNotificationLabel,
        onSendTestNotification = {
            scope.launch {
                val result = dependencies.notifier.schedule(testNotification, after = 5.seconds)
                testNotificationLabel =
                    when (result) {
                        is Outcome.Success -> {
                            "Arrives in about 5 seconds — try backgrounding the app"
                        }

                        is Outcome.Failure -> {
                            if (result.error ==
                                NotificationFault.NotPermitted
                            ) {
                                "Allow notifications first"
                            } else {
                                "Couldn't schedule it"
                            }
                        }
                    }
            }
        },
        premiumActive = PREMIUM_ENTITLEMENT in entitlements,
        onOpenPremium = onOpenPremium,
        onOpenDiagnostics = onOpenDiagnostics,
        onOpenRealtime = onOpenRealtime,
        onOpenCatalog = onOpenCatalog,
        onOpenAbout = onOpenAbout,
        onLogOut = onLogOut,
    )
}
