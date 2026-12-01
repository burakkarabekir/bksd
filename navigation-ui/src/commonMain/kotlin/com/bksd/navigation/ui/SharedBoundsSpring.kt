package com.bksd.navigation.ui

import androidx.compose.animation.BoundsTransform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

@Composable
internal fun rememberSharedBoundsSpring(): BoundsTransform {
    val spring = Tokens.motion.defaultSpatial.withoutOvershoot()
    return remember(spring) { BoundsTransform { _, _ -> spring.spec() } }
}

@Preview
@Composable
private fun SharedBoundsSpringPreview() {
    rememberSharedBoundsSpring()
}
