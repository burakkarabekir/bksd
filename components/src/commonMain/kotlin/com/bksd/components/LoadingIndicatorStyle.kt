package com.bksd.components

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

public enum class LoadingIndicatorStyle { Platform, Arc, Ticks }

public val LocalLoadingIndicatorStyle: ProvidableCompositionLocal<LoadingIndicatorStyle> =
    compositionLocalOf { LoadingIndicatorStyle.Platform }

internal expect val platformLoadingIndicatorStyle: LoadingIndicatorStyle

internal fun LoadingIndicatorStyle.resolved(): LoadingIndicatorStyle =
    if (this == LoadingIndicatorStyle.Platform) platformLoadingIndicatorStyle else this
