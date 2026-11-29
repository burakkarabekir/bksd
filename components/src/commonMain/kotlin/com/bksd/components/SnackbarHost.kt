package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay

/**
 * Hosts the current snackbar of [state], auto-dismissing after [displayMillis]
 * or when the action is invoked.
 */
@Composable
public fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    displayMillis: Int = 4_000,
) {
    val message = state.current ?: return
    LaunchedEffect(message.id) {
        delay(displayMillis.toLong())
        state.dismiss()
    }
    Snackbar(
        message = message.text,
        modifier = modifier,
        actionLabel = message.actionLabel,
        onAction =
            message.onAction?.let { action ->
                {
                    action()
                    state.dismiss()
                }
            },
    )
}

@Preview
@Composable
private fun SnackbarHostPreview() {
    val state = remember { SnackbarHostState().also { it.show("Saved", actionLabel = "Undo", onAction = {}) } }
    SnackbarHost(state = state)
}
