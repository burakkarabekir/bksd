package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog

/** Token-styled alert dialog with a confirm and an optional dismiss action. */
@Composable
public fun AlertDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = title,
            message = message,
            confirmLabel = confirmLabel,
            onConfirm = onConfirm,
            modifier = modifier,
            dismissLabel = dismissLabel,
            onDismiss = onDismiss ?: onDismissRequest,
        )
    }
}

@Preview
@Composable
private fun AlertDialogPreview() {
    AlertDialog(
        title = "Delete entry?",
        message = "This cannot be undone.",
        confirmLabel = "Delete",
        onConfirm = {},
        onDismissRequest = {},
        dismissLabel = "Cancel",
    )
}
