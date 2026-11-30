package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.AlertDialogContent

@Composable
internal fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialogContent(
        title = "Log out?",
        message = "Your cached products stay on this device.",
        confirmLabel = "Log out",
        onConfirm = onConfirm,
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun LogoutDialogPreview() {
    LogoutDialog(onConfirm = {}, onDismiss = {})
}
