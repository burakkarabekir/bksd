package com.bksd.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

@Composable
internal fun MessageLayout(
    title: String,
    titleColor: Color,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(Tokens.spacing.space6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BasicText(
            text = title,
            style =
                Tokens.typography.titleMedium.copy(
                    color = titleColor,
                    textAlign = TextAlign.Center,
                ),
        )
        if (description != null) {
            Spacer(modifier = Modifier.height(Tokens.spacing.space2))
            BasicText(
                text = description,
                style =
                    Tokens.typography.bodyMedium.copy(
                        color = Tokens.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    ),
            )
        }
        if (onAction != null && actionLabel != null) {
            Spacer(modifier = Modifier.height(Tokens.spacing.space4))
            Button(text = actionLabel, onClick = onAction, style = ButtonStyle.Secondary)
        }
    }
}

@Preview
@Composable
private fun MessageLayoutPreview() {
    MessageLayout(
        title = "Nothing here yet",
        titleColor = Tokens.colors.onSurface,
        description = "Items you add will show up here.",
        actionLabel = "Refresh",
        onAction = {},
    )
}
