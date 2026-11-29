package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

/** Empty-state view: title, optional description, optional action. */
@Composable
public fun EmptyView(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    MessageLayout(
        title = title,
        titleColor = Tokens.colors.onSurface,
        modifier = modifier,
        description = description,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Preview
@Composable
private fun EmptyViewPreview() {
    EmptyView(title = "No items yet", description = "Pull to refresh.")
}
