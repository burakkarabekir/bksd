package com.bksd.design.tokens

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable

/**
 * Durations in milliseconds and easings for timed transitions, and springs for everything
 * else: spatial springs move, resize and reshape; effects springs change color and alpha.
 */
@Immutable
public class MotionTokens(
    public val fastMillis: Int,
    public val mediumMillis: Int,
    public val slowMillis: Int,
    public val standardEasing: Easing,
    public val emphasizedEasing: Easing,
    public val exitEasing: Easing,
    public val fastSpatial: MotionSpring,
    public val defaultSpatial: MotionSpring,
    public val slowSpatial: MotionSpring,
    public val fastEffects: MotionSpring,
    public val defaultEffects: MotionSpring,
    public val slowEffects: MotionSpring,
) {
    internal fun withoutOvershoot(): MotionTokens =
        MotionTokens(
            fastMillis = fastMillis,
            mediumMillis = mediumMillis,
            slowMillis = slowMillis,
            standardEasing = standardEasing,
            emphasizedEasing = emphasizedEasing,
            exitEasing = exitEasing,
            fastSpatial = fastSpatial.withoutOvershoot(),
            defaultSpatial = defaultSpatial.withoutOvershoot(),
            slowSpatial = slowSpatial.withoutOvershoot(),
            fastEffects = fastEffects,
            defaultEffects = defaultEffects,
            slowEffects = slowEffects,
        )
}
