package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.bksd.permissions.Permission
import com.bksd.permissions.rememberPermissionState
import com.bksd.state.Session
import com.bksd.state.SessionKey
import com.bksd.state.ThemeModeKey

@Composable
internal fun SettingsRoot(
    dependencies: SampleDependencies,
    onOpenCatalog: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogOut: () -> Unit,
) {
    val stateStore = dependencies.stateStore
    val camera = rememberPermissionState(Permission.Camera)
    val notifications = rememberPermissionState(Permission.Notifications)
    val themeMode by stateStore.getState(ThemeModeKey)
    val session by stateStore.getState(SessionKey)
    SettingsScreen(
        userName = (session as? Session.LoggedIn)?.userId.orEmpty(),
        themeMode = themeMode,
        onThemeModeChange = { stateStore.setState(ThemeModeKey, it) },
        cameraStatus = camera.status,
        onCameraAccess = { camera.requestOrOpenSettings() },
        notificationsStatus = notifications.status,
        onNotificationsAccess = { notifications.requestOrOpenSettings() },
        onOpenCatalog = onOpenCatalog,
        onOpenAbout = onOpenAbout,
        onLogOut = onLogOut,
    )
}
