package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/** A surface container clipped and styled by shape and surface tokens. */
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val clickModifier =
        if (onClick != null) Modifier.rippleClickable(onClick = onClick) else Modifier
    Box(
        modifier =
            modifier
                .clip(Tokens.shapes.medium)
                .background(Tokens.colors.surface)
                .border(width = 1.dp, color = Tokens.colors.outline, shape = Tokens.shapes.medium)
                .then(clickModifier)
                .padding(Tokens.spacing.space4),
    ) {
        content()
    }
}

@Preview
@Composable
private fun CardPreview() {
    Card {
        BasicText(text = "Card content")
    }
}
