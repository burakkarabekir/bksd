package com.bksd.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

private const val TICK_COUNT = 8
private const val REVOLUTION_MILLIS = 800
private const val FULL_TURN = 360f
private const val INNER_RADIUS_FRACTION = 0.5f
private const val TICK_WIDTH_FRACTION = 0.11f
private const val FAINTEST_ALPHA = 0.25f

@Composable
internal fun LoadingTicks(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    revealed: Float? = null,
) {
    val transition = rememberInfiniteTransition()
    val phase =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = TICK_COUNT.toFloat(),
            animationSpec = infiniteRepeatable(tween(durationMillis = REVOLUTION_MILLIS, easing = LinearEasing)),
        )
    Canvas(modifier = modifier.fixedSize(size)) {
        val radius = this.size.minDimension / 2
        val tickWidth = this.size.minDimension * TICK_WIDTH_FRACTION
        val leading = phase.value.toInt() % TICK_COUNT
        val shownTicks = if (revealed == null) TICK_COUNT else (revealed.coerceIn(0f, 1f) * TICK_COUNT).toInt()
        repeat(shownTicks) { index ->
            val behind = (leading - index + TICK_COUNT) % TICK_COUNT
            val alpha = if (revealed == null) 1f - (1f - FAINTEST_ALPHA) * behind / (TICK_COUNT - 1) else 1f
            rotate(degrees = FULL_TURN * index / TICK_COUNT) {
                drawLine(
                    color = color.copy(alpha = color.alpha * alpha),
                    start = Offset(center.x, center.y - radius * INNER_RADIUS_FRACTION),
                    end = Offset(center.x, center.y - radius + tickWidth / 2),
                    strokeWidth = tickWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Preview
@Composable
private fun LoadingTicksPreview() {
    LoadingTicks(color = Tokens.colors.onSurfaceVariant)
}
