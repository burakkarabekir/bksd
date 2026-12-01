package com.bksd.design.tokens

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable

@Immutable
public class MotionSpring(
    public val dampingRatio: Float,
    public val stiffness: Float,
) {
    public fun <T> spec(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = dampingRatio, stiffness = stiffness, visibilityThreshold = visibilityThreshold)

    override fun equals(other: Any?): Boolean =
        other is MotionSpring && other.dampingRatio == dampingRatio && other.stiffness == stiffness

    override fun hashCode(): Int = 31 * dampingRatio.hashCode() + stiffness.hashCode()

    override fun toString(): String = "MotionSpring(dampingRatio=$dampingRatio, stiffness=$stiffness)"

    internal fun withoutOvershoot(): MotionSpring =
        if (dampingRatio >= 1f) this else MotionSpring(dampingRatio = 1f, stiffness = stiffness)
}
