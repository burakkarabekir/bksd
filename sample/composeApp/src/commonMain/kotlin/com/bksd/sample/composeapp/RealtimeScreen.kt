package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.ListItem
import com.bksd.components.Screen
import com.bksd.components.SegmentedControl
import com.bksd.components.SettingsRow
import com.bksd.components.TextField
import com.bksd.components.TopBar
import com.bksd.design.tokens.Tokens
import kotlinx.collections.immutable.persistentListOf

private val gateLabels = persistentListOf("Gate closed", "Gate open")

@Composable
internal fun RealtimeScreen(
    state: RealtimeState,
    onAction: (RealtimeAction) -> Unit,
    onBack: () -> Unit,
) {
    Screen(
        topBar = {
            TopBar(
                title = "Realtime",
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
            TextField(
                value = state.url,
                onValueChange = { onAction(RealtimeAction.UrlChange(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = "Server URL",
            )
            SegmentedControl(
                options = gateLabels,
                selectedIndex = if (state.gateOpen) 1 else 0,
                onSelect = { index -> onAction(RealtimeAction.GateChange(open = index == 1)) },
            )
            SettingsRow(title = "State", supportingText = state.status)
            Button(
                text = "Retry now",
                onClick = { onAction(RealtimeAction.RetryNow) },
                style = ButtonStyle.Ghost,
                enabled = state.canRetry,
            )
            TextField(
                value = state.draft,
                onValueChange = { onAction(RealtimeAction.DraftChange(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = "Message",
                errorText = state.notice,
            )
            Button(
                text = "Send",
                onClick = { onAction(RealtimeAction.SendText) },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.connected && state.draft.isNotEmpty(),
            )
            Button(
                text = "Send 3 bytes",
                onClick = { onAction(RealtimeAction.SendBytes) },
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.Ghost,
                enabled = state.connected,
            )
            state.frames.forEach { line -> ListItem(headline = line) }
        }
    }
}

@Preview
@Composable
private fun RealtimeScreenPreview() {
    RealtimeScreen(
        state =
            RealtimeState(
                url = REALTIME_DEFAULT_URL,
                gateOpen = true,
                status = "Connected",
                connected = true,
                draft = "hello",
                frames = persistentListOf("Received: hello", "Sent: hello"),
            ),
        onAction = {},
        onBack = {},
    )
}
