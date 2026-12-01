package com.bksd.navigation.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.scene.Scene
import com.bksd.design.tokens.MotionTokens
import com.bksd.navigation.Route

internal typealias SceneTransition = AnimatedContentTransitionScope<Scene<Route>>.() -> ContentTransform

private const val OUTGOING_SHIFT_DIVISOR = 4
private const val BACK_PREVIEW_SCALE = 0.9f
private const val BACK_REVEAL_SCALE = 0.96f

internal fun pushTransition(motion: MotionTokens): SceneTransition {
    val slide = motion.defaultSpatial.withoutOvershoot().spec<IntOffset>()
    val fade = motion.defaultEffects.spec<Float>()
    return {
        (slideInHorizontally(slide) { it } + fadeIn(fade)) togetherWith
            (slideOutHorizontally(slide) { -it / OUTGOING_SHIFT_DIVISOR } + fadeOut(fade))
    }
}

internal fun popTransition(motion: MotionTokens): SceneTransition {
    val slide = motion.defaultSpatial.withoutOvershoot().spec<IntOffset>()
    val fade = motion.defaultEffects.spec<Float>()
    return {
        (slideInHorizontally(slide) { -it / OUTGOING_SHIFT_DIVISOR } + fadeIn(fade)) togetherWith
            (slideOutHorizontally(slide) { it } + fadeOut(fade))
    }
}

internal fun predictivePopTransition(motion: MotionTokens): SceneTransition {
    val scale = motion.defaultSpatial.withoutOvershoot().spec<Float>()
    val slide = motion.defaultSpatial.withoutOvershoot().spec<IntOffset>()
    val fade = motion.defaultEffects.spec<Float>()
    return {
        (scaleIn(scale, initialScale = BACK_REVEAL_SCALE) + fadeIn(fade)) togetherWith
            (
                scaleOut(scale, targetScale = BACK_PREVIEW_SCALE) +
                    slideOutHorizontally(slide) { it / OUTGOING_SHIFT_DIVISOR } +
                    fadeOut(fade)
            )
    }
}
