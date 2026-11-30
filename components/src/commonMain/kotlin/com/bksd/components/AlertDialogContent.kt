package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

/**
 * The alert dialog's card without a window, for hosts that already provide one (such as a
 * dialog route). [onDismiss] runs when the dismiss action, shown only with a [dismissLabel], is used.
 */
@Composable
public fun AlertDialogContent(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: () -> Unit = {},
) {
    Column(
        modifier =
            modifier
                .clip(Tokens.shapes.large)
                .background(Tokens.colors.surface)
                .padding(Tokens.spacing.space5),
    ) {
        BasicText(
            text = title,
            style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onSurface),
        )
        Spacer(modifier = Modifier.height(Tokens.spacing.space2))
        BasicText(
            text = message,
            style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
        )
        Spacer(modifier = Modifier.height(Tokens.spacing.space4))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space2, Alignment.End),
        ) {
            if (dismissLabel != null) {
                Button(text = dismissLabel, onClick = onDismiss, style = ButtonStyle.Ghost)
            }
            Button(text = confirmLabel, onClick = onConfirm)
        }
    }
}

@Preview
@Composable
private fun AlertDialogContentPreview() {
    AlertDialogContent(
        title = "Log out?",
        message = "You can log back in any time.",
        confirmLabel = "Log out",
        onConfirm = {},
        dismissLabel = "Cancel",
    )
}
