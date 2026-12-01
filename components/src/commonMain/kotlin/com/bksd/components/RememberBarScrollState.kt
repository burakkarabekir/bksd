package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.bksd.design.tokens.Tokens

@Composable
public fun rememberBarScrollState(
    mode: BarScrollMode = BarScrollMode.ExpandOnScrollUp,
    collapseDistance: Dp = Tokens.spacing.space8 * 2,
): BarScrollState {
    val distancePx = with(LocalDensity.current) { collapseDistance.toPx() }
    return rememberSaveable(
        distancePx,
        mode,
        saver =
            Saver(
                save = { state -> state.offsetPx },
                restore = { offsetPx -> BarScrollState(distancePx, mode, offsetPx) },
            ),
    ) { BarScrollState(distancePx, mode) }
}
