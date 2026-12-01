package com.bksd.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val PullThreshold = 64.dp
private val MaxPull = 96.dp
private val IndicatorSize = 40.dp
private const val DRAG_FACTOR = 0.5f

/**
 * Wraps vertically scrollable [content] with a token-styled pull-to-refresh gesture.
 * Releasing past the threshold calls [onRefresh] once; the caller flips [refreshing]
 * while the refresh runs and back when it settles.
 */
@Composable
public fun PullToRefreshBox(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorPadding: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val thresholdPx = with(density) { PullThreshold.toPx() }
    val maxPullPx = with(density) { MaxPull.toPx() }
    val scope = rememberCoroutineScope()
    val pull = remember { Animatable(0f) }
    val refreshingNow = rememberUpdatedState(refreshing)
    val onRefreshNow = rememberUpdatedState(onRefresh)
    val settleMillis = Tokens.motion.mediumMillis
    val settleEasing = Tokens.motion.standardEasing
    val connection =
        remember(scope, thresholdPx, maxPullPx, settleMillis, settleEasing) {
            PullConnection(
                scope = scope,
                pull = pull,
                thresholdPx = thresholdPx,
                maxPullPx = maxPullPx,
                settleMillis = settleMillis,
                refreshing = { refreshingNow.value },
                onRefresh = { onRefreshNow.value.invoke() },
            )
        }
    LaunchedEffect(refreshing) {
        val target = if (refreshing) thresholdPx else 0f
        pull.animateTo(target, tween(durationMillis = settleMillis, easing = settleEasing))
    }
    Box(modifier = modifier.clipToBounds().nestedScroll(connection)) {
        content()
        if (refreshing || pull.value > 0f) {
            val indicatorSizePx = with(density) { IndicatorSize.toPx() }
            val indicatorPaddingPx = with(density) { indicatorPadding.toPx() }
            PullIndicator(
                progress = pull.value / thresholdPx,
                refreshing = refreshing,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset {
                            IntOffset(
                                x = 0,
                                y = (indicatorPaddingPx + pull.value - indicatorSizePx).roundToInt(),
                            )
                        },
            )
        }
    }
}

private class PullConnection(
    private val scope: CoroutineScope,
    private val pull: Animatable<Float, *>,
    private val thresholdPx: Float,
    private val maxPullPx: Float,
    private val settleMillis: Int,
    private val refreshing: () -> Boolean,
    private val onRefresh: () -> Unit,
) : NestedScrollConnection {
    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (source != NestedScrollSource.UserInput || available.y >= 0f || pull.value <= 0f) {
            return Offset.Zero
        }
        val consumed = (pull.value + available.y * DRAG_FACTOR).coerceAtLeast(0f) - pull.value
        scope.launch { pull.snapTo(pull.value + consumed) }
        return Offset(x = 0f, y = consumed / DRAG_FACTOR)
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f || refreshing()) {
            return Offset.Zero
        }
        val target = (pull.value + available.y * DRAG_FACTOR).coerceAtMost(maxPullPx)
        scope.launch { pull.snapTo(target) }
        return Offset(x = 0f, y = available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (pull.value <= 0f) return Velocity.Zero
        val fired = pull.value >= thresholdPx && !refreshing()
        if (fired) {
            onRefresh()
            pull.animateTo(thresholdPx, tween(durationMillis = settleMillis))
        } else if (!refreshing()) {
            pull.animateTo(0f, tween(durationMillis = settleMillis))
        }
        return available
    }
}

@Preview
@Composable
private fun PullToRefreshBoxPreview() {
    PullToRefreshBox(refreshing = true, onRefresh = {}, modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(items = List(8) { "Row ${it + 1}" }) { row ->
                ListItem(headline = row)
            }
        }
    }
}
