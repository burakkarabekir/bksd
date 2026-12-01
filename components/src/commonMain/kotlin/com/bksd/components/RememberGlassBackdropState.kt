package com.bksd.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.HazeState

@Composable
public fun rememberGlassBackdropState(): GlassBackdropState = remember { GlassBackdropState(HazeState()) }
