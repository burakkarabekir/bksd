package com.bksd.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class SnackbarMessage(
    val id: Long,
    val text: String,
    val actionLabel: String?,
    val onAction: (() -> Unit)?,
)

/**
 * Shows one snackbar message at a time; a new message replaces the current
 * one. Use from the composition's thread.
 */
@Stable
public class SnackbarHostState {
    private var counter: Long = 0

    internal var current: SnackbarMessage? by mutableStateOf(null)
        private set

    /** Shows [message], replacing any current one. */
    public fun show(
        message: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        counter += 1
        current = SnackbarMessage(id = counter, text = message, actionLabel = actionLabel, onAction = onAction)
    }

    /** Dismisses the current message, if any. */
    public fun dismiss() {
        current = null
    }
}
