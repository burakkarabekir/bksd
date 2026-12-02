package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.Screen
import com.bksd.components.SettingsRow
import com.bksd.components.TopBar
import com.bksd.design.tokens.Tokens
import com.bksd.haptics.HapticEffect

@Composable
internal fun DiagnosticsScreen(
    registrationLabel: String,
    pushLabel: String,
    onSimulatePush: () -> Unit,
    secureLabel: String,
    onCheckSecureStorage: () -> Unit,
    actionLabel: String,
    humLabel: String,
    onPlayHaptic: (HapticEffect) -> Unit,
    onHum: () -> Unit,
    onBack: () -> Unit,
) {
    Screen(
        topBar = {
            TopBar(
                title = "Diagnostics",
                navigation = { Button(text = "Back", onClick = onBack, style = ButtonStyle.Ghost) },
            )
        },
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
            SettingsRow(title = "Push registration", supportingText = registrationLabel)
            SettingsRow(title = "Simulate push message", supportingText = pushLabel, onClick = onSimulatePush)
            SettingsRow(title = "Secure storage check", supportingText = secureLabel, onClick = onCheckSecureStorage)
            SettingsRow(title = "Last notification action", supportingText = actionLabel)
            SettingsRow(
                title = "Haptic: tick",
                supportingText = "A light click for a step",
                onClick = { onPlayHaptic(HapticEffect.Tick) },
            )
            SettingsRow(
                title = "Haptic: soft tap",
                supportingText = "A gentle tap",
                onClick = { onPlayHaptic(HapticEffect.SoftTap) },
            )
            SettingsRow(
                title = "Haptic: firm tap",
                supportingText = "A strong tap that confirms",
                onClick = { onPlayHaptic(HapticEffect.FirmTap) },
            )
            SettingsRow(title = "Haptic: hum for one second", supportingText = humLabel, onClick = onHum)
        }
    }
}

@Preview
@Composable
private fun DiagnosticsScreenPreview() {
    DiagnosticsScreen(
        registrationLabel = "No token yet",
        pushLabel = "Runs a data message through the push path",
        onSimulatePush = {},
        secureLabel = "Passed: wrote, read back and removed a secret",
        onCheckSecureStorage = {},
        actionLabel = "None tapped yet",
        humLabel = "Supported on this device",
        onPlayHaptic = {},
        onHum = {},
        onBack = {},
    )
}
