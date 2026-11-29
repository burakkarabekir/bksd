package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

/** Success-state view: title, optional description, optional action. */
@Composable
public fun SuccessView(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    MessageLayout(
        title = title,
        titleColor = Tokens.colors.accent,
        modifier = modifier,
        description = description,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Preview
@Composable
private fun SuccessViewPreview() {
    SuccessView(title = "All done", description = "Your changes were saved.")
}
