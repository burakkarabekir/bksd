package com.bksd.design.tokens

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable

/** Durations in milliseconds and the easings bksd animations use. */
@Immutable
public class MotionTokens(
    public val fastMillis: Int,
    public val mediumMillis: Int,
    public val slowMillis: Int,
    public val standardEasing: Easing,
    public val emphasizedEasing: Easing,
    public val exitEasing: Easing,
)
