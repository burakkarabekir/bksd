package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens
import com.bksd.components.generated.resources.Res
import com.bksd.components.generated.resources.retry
import org.jetbrains.compose.resources.stringResource

/** Error-state view. With an action and no label, the label defaults to the retry resource. */
@Composable
public fun ErrorView(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    MessageLayout(
        title = title,
        titleColor = Tokens.colors.error,
        modifier = modifier,
        description = description,
        actionLabel = actionLabel ?: if (onAction != null) stringResource(Res.string.retry) else null,
        onAction = onAction,
    )
}

@Preview
@Composable
private fun ErrorViewPreview() {
    ErrorView(title = "Something went wrong", description = "Check your connection.", onAction = {})
}
