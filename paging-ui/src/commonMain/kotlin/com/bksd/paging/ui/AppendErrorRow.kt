package com.bksd.paging.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.design.tokens.Tokens
import com.bksd.paging.ui.generated.resources.Res
import com.bksd.paging.ui.generated.resources.retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AppendErrorRow(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = Tokens.spacing.space4, vertical = Tokens.spacing.space3),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = message,
            style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
            modifier = Modifier.weight(1f),
        )
        Button(text = stringResource(Res.string.retry), onClick = onRetry, style = ButtonStyle.Ghost)
    }
}

@Preview
@Composable
private fun AppendErrorRowPreview() {
    AppendErrorRow(message = "Couldn't load more", onRetry = {})
}
