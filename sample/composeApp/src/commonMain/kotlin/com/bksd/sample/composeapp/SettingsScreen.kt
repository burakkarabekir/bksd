package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.BarScrollMode
import com.bksd.components.Screen
import com.bksd.components.SegmentedControl
import com.bksd.components.SettingsRow
import com.bksd.components.TopBar
import com.bksd.components.barScroll
import com.bksd.components.rememberBarScrollState
import com.bksd.design.tokens.Tokens
import com.bksd.permissions.PermissionStatus
import com.bksd.state.ThemeMode
import kotlinx.collections.immutable.persistentListOf

private val themeModes = persistentListOf(ThemeMode.Auto, ThemeMode.Light, ThemeMode.Dark)
private val themeModeLabels = persistentListOf("Auto", "Light", "Dark")

@Composable
internal fun SettingsScreen(
    userName: String,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    cameraStatus: PermissionStatus,
    onCameraAccess: () -> Unit,
    notificationsStatus: PermissionStatus,
    onNotificationsAccess: () -> Unit,
    testNotificationLabel: String,
    onSendTestNotification: () -> Unit,
    premiumActive: Boolean,
    onOpenPremium: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenRealtime: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogOut: () -> Unit,
) {
    val barScroll =
        rememberBarScrollState(
            mode = BarScrollMode.ExpandAtTop,
            collapseDistance =
                Tokens.spacing.space7 * 2,
        )
    Screen(
        modifier = Modifier.barScroll(barScroll),
        topBar = { TopBar(title = "Settings", largeTitle = true, scrollState = barScroll) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(Tokens.spacing.space4),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
        ) {
            BasicText(
                text = "Logged in as $userName",
                style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
            )
            BasicText(
                text = "Theme",
                style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onBackground),
            )
            SegmentedControl(
                options = themeModeLabels,
                selectedIndex = themeModes.indexOf(themeMode),
                onSelect = { index -> onThemeModeChange(themeModes[index]) },
            )
            SettingsRow(title = "Camera", supportingText = permissionLabel(cameraStatus), onClick = onCameraAccess)
            SettingsRow(
                title = "Notifications",
                supportingText = permissionLabel(notificationsStatus),
                onClick = onNotificationsAccess,
            )
            SettingsRow(
                title = "Premium",
                supportingText = if (premiumActive) "Active" else "Unlock the premium badge",
                onClick = onOpenPremium,
            )
            SettingsRow(
                title = "Send test notification",
                supportingText = testNotificationLabel,
                onClick = onSendTestNotification,
            )
            SettingsRow(
                title = "Diagnostics",
                supportingText = "Push and secure storage checks",
                onClick = onOpenDiagnostics,
            )
            SettingsRow(
                title = "Realtime",
                supportingText = "A WebSocket that reconnects",
                onClick = onOpenRealtime,
            )
            SettingsRow(title = "Component catalog", supportingText = "Every bksd component", onClick = onOpenCatalog)
            SettingsRow(title = "About", onClick = onOpenAbout)
            SettingsRow(title = "Log out", onClick = onLogOut)
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(
        userName = "Ada",
        themeMode = ThemeMode.Auto,
        onThemeModeChange = {},
        cameraStatus = PermissionStatus.Granted,
        onCameraAccess = {},
        notificationsStatus = PermissionStatus.NotGranted(canRequest = false),
        onNotificationsAccess = {},
        testNotificationLabel = "Schedules a notification that opens a product",
        onSendTestNotification = {},
        premiumActive = false,
        onOpenPremium = {},
        onOpenDiagnostics = {},
        onOpenRealtime = {},
        onOpenCatalog = {},
        onOpenAbout = {},
        onLogOut = {},
    )
}
