package com.bksd.navigation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.bksd.design.tokens.MotionTokens

private const val DISMISS_FRACTION = 0.3f
private const val DISMISS_VELOCITY = 1_500f

@Stable
internal class SheetState {
    private val shown = Animatable(0f)
    var height by mutableIntStateOf(0)
    var dragOffset by mutableFloatStateOf(0f)
        private set

    val visibleFraction: Float get() = shown.value

    val offset: Float get() = (1f - shown.value) * height + dragOffset

    suspend fun show(motion: MotionTokens) {
        shown.animateTo(1f, tween(motion.mediumMillis, easing = motion.emphasizedEasing))
    }

    suspend fun hide(motion: MotionTokens) {
        shown.animateTo(0f, tween(motion.mediumMillis, easing = motion.exitEasing))
    }

    fun dragBy(delta: Float) {
        dragOffset = (dragOffset + delta).coerceAtLeast(0f)
    }

    fun shouldDismiss(velocity: Float): Boolean = dragOffset > height * DISMISS_FRACTION || velocity > DISMISS_VELOCITY

    suspend fun settle(motion: MotionTokens) {
        animate(dragOffset, 0f, animationSpec = tween(motion.fastMillis, easing = motion.standardEasing)) { value, _ ->
            dragOffset = value
        }
    }
}
