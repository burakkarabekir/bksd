package com.bksd.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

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
    val message = state.current
    val motion = Tokens.motion
    LaunchedEffect(message?.id) {
        if (message != null) {
            delay(displayMillis.toLong().milliseconds)
            state.dismiss()
        }
    }
    AnimatedContent(
        targetState = message,
        modifier = modifier,
        transitionSpec = {
            (slideInVertically(motion.defaultSpatial.spec()) { it } + fadeIn(motion.defaultEffects.spec())) togetherWith
                (slideOutVertically(motion.defaultEffects.spec()) { it } + fadeOut(motion.defaultEffects.spec()))
        },
        contentKey = { shown -> shown?.id },
    ) { shown ->
        if (shown != null) {
            Snackbar(
                message = shown.text,
                actionLabel = shown.actionLabel,
                onAction =
                    shown.onAction?.let { action ->
                        {
                            action()
                            state.dismiss()
                        }
                    },
            )
        }
    }
}

@Preview
@Composable
private fun SnackbarHostPreview() {
    val state = remember { SnackbarHostState().also { it.show("Saved", actionLabel = "Undo", onAction = {}) } }
    SnackbarHost(state = state)
}
