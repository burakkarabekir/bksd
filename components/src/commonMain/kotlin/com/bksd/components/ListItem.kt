package com.bksd.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/** A list row: headline, optional supporting text, optional leading/trailing slots. */
@Composable
public fun ListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val clickModifier =
        if (onClick != null) Modifier.rippleClickable(onClick = onClick) else Modifier
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .then(clickModifier)
                .padding(horizontal = Tokens.spacing.space4, vertical = Tokens.spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
    ) {
        leading?.invoke()
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = headline,
                style = Tokens.typography.bodyLarge.copy(color = Tokens.colors.onSurface),
            )
            if (supportingText != null) {
                BasicText(
                    text = supportingText,
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
                )
            }
        }
        trailing?.invoke()
    }
}

@Preview
@Composable
private fun ListItemPreview() {
    ListItem(
        headline = "Item headline",
        supportingText = "Supporting text",
        onClick = {},
    )
}
