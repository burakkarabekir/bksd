package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.bksd.design.tokens.Tokens

@Composable
public fun rememberBarScrollState(collapseDistance: Dp = Tokens.spacing.space8 * 2): BarScrollState {
    val distancePx = with(LocalDensity.current) { collapseDistance.toPx() }
    return remember(distancePx) { BarScrollState(distancePx) }
}
