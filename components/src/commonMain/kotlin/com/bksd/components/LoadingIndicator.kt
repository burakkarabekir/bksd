package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

private const val ARC_STROKE_FRACTION = 0.1f

@Composable
public fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    size: Dp = 20.dp,
    style: LoadingIndicatorStyle = LocalLoadingIndicatorStyle.current,
) {
    val described = modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
    if (style.resolved() == LoadingIndicatorStyle.Ticks) {
        LoadingTicks(color = color.takeOrElse { Tokens.colors.onSurfaceVariant }, modifier = described, size = size)
    } else {
        LoadingArc(
            color = color.takeOrElse { Tokens.colors.accent },
            modifier = described,
            size = size,
            strokeWidth = size * ARC_STROKE_FRACTION,
        )
    }
}

@Preview
@Composable
private fun LoadingIndicatorPreview() {
    LoadingIndicator(style = LoadingIndicatorStyle.Ticks)
}
