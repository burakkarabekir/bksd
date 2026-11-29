package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/** The snackbar visual: inverse surface with a message and optional action. */
@Composable
public fun Snackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = Tokens.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(Tokens.spacing.space4)
                .clip(Tokens.shapes.medium)
                .background(colors.onSurface)
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = Tokens.spacing.space4, vertical = Tokens.spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
    ) {
        BasicText(
            text = message,
            style = Tokens.typography.bodyMedium.copy(color = colors.surface),
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            BasicText(
                text = actionLabel,
                style = Tokens.typography.labelLarge.copy(color = colors.accent),
                modifier =
                    Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .rippleClickable(role = Role.Button, onClick = onAction)
                        .padding(Tokens.spacing.space2),
            )
        }
    }
}

@Preview
@Composable
private fun SnackbarPreview() {
    Snackbar(message = "Saved", actionLabel = "Undo", onAction = {})
}
