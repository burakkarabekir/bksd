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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/** Screen header: title with optional navigation and action slots. */
@Composable
public fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .background(Tokens.colors.surface)
                .padding(horizontal = Tokens.spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space2),
    ) {
        navigation?.invoke()
        BasicText(
            text = title,
            style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onSurface),
            modifier = Modifier.weight(1f).padding(horizontal = Tokens.spacing.space2),
        )
        actions?.invoke()
    }
}

@Preview
@Composable
private fun TopBarPreview() {
    TopBar(title = "Catalog")
}
