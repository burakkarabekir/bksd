package com.bksd.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

@Composable
internal fun PullIndicator(
    progress: Float,
    refreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = Tokens.colors
    Box(
        modifier =
            modifier
                .size(40.dp)
                .shadow(elevation = 4.dp, shape = Tokens.shapes.full)
                .background(color = colors.surface, shape = Tokens.shapes.full),
        contentAlignment = Alignment.Center,
    ) {
        if (LocalLoadingIndicatorStyle.current.resolved() == LoadingIndicatorStyle.Ticks) {
            LoadingTicks(color = colors.onSurfaceVariant, revealed = if (refreshing) null else progress)
        } else if (refreshing) {
            LoadingArc(color = colors.accent)
        } else {
            val fraction = progress.coerceIn(0f, 1f)
            Canvas(modifier = Modifier.fixedSize(20.dp)) {
                val stroke = 2.dp.toPx()
                drawArc(
                    color = colors.accent,
                    startAngle = fraction * 180f - 90f,
                    sweepAngle = 270f * fraction,
                    useCenter = false,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Preview
@Composable
private fun PullIndicatorPreview() {
    PullIndicator(progress = 0.8f, refreshing = false)
}
