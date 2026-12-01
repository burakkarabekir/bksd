package com.bksd.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

@Composable
internal fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space2),
    ) {
        repeat(pageCount) { index ->
            val current = index == currentPage
            val width by animateDpAsState(
                if (current) Tokens.spacing.space6 else Tokens.spacing.space2,
                Tokens.motion.defaultSpatial.spec(),
            )
            val color by animateColorAsState(
                if (current) Tokens.colors.accent else Tokens.colors.outline,
                Tokens.motion.defaultEffects.spec(),
            )
            Box(
                modifier =
                    Modifier
                        .height(Tokens.spacing.space2)
                        .width(width)
                        .clip(Tokens.shapes.full)
                        .background(color),
            )
        }
    }
}

@Preview
@Composable
private fun PageIndicatorPreview() {
    PageIndicator(pageCount = 3, currentPage = 1)
}
