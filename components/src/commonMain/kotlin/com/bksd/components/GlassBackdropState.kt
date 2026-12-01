package com.bksd.components

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Stable
public class GlassBackdropState internal constructor(
    internal val haze: HazeState,
)

public val LocalGlassBackdrop: ProvidableCompositionLocal<GlassBackdropState?> = compositionLocalOf { null }

public fun Modifier.glassBackdrop(state: GlassBackdropState): Modifier = hazeSource(state.haze)
