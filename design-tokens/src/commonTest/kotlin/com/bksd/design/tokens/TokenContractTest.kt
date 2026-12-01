package com.bksd.design.tokens

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import assertk.assertions.isNotEqualTo
import kotlin.test.Test

class TokenContractTest {
    @Test
    fun `spacing follows the 4dp grid`() {
        val spacing = baselineTheme.light.spacing
        assertThat(spacing.space1).isEqualTo(4.dp)
        assertThat(spacing.space2).isEqualTo(8.dp)
        assertThat(spacing.space3).isEqualTo(12.dp)
        assertThat(spacing.space4).isEqualTo(16.dp)
        assertThat(spacing.space5).isEqualTo(20.dp)
        assertThat(spacing.space6).isEqualTo(24.dp)
        assertThat(spacing.space7).isEqualTo(28.dp)
        assertThat(spacing.space8).isEqualTo(32.dp)
    }

    @Test
    fun `motion defaults are 150 300 500 milliseconds`() {
        val motion = baselineTheme.light.motion
        assertThat(motion.fastMillis).isEqualTo(150)
        assertThat(motion.mediumMillis).isEqualTo(300)
        assertThat(motion.slowMillis).isEqualTo(500)
        assertThat(motion.standardEasing).isNotEqualTo(motion.emphasizedEasing)
        assertThat(motion.standardEasing).isNotEqualTo(motion.exitEasing)
    }

    @Test
    fun `baseline spatial springs overshoot and effects springs do not`() {
        val motion = baselineTheme.light.motion
        listOf(motion.fastSpatial, motion.defaultSpatial, motion.slowSpatial).forEach { spring ->
            assertThat(spring.dampingRatio).isLessThan(1f)
        }
        listOf(motion.fastEffects, motion.defaultEffects, motion.slowEffects).forEach { spring ->
            assertThat(spring.dampingRatio).isEqualTo(1f)
        }
    }

    @Test
    fun `baseline springs get softer from fast to slow`() {
        val motion = baselineTheme.light.motion
        assertThat(motion.fastSpatial.stiffness).isGreaterThan(motion.defaultSpatial.stiffness)
        assertThat(motion.defaultSpatial.stiffness).isGreaterThan(motion.slowSpatial.stiffness)
        assertThat(motion.fastEffects.stiffness).isGreaterThan(motion.defaultEffects.stiffness)
        assertThat(motion.defaultEffects.stiffness).isGreaterThan(motion.slowEffects.stiffness)
    }

    @Test
    fun `a spring token builds a spec with its values`() {
        val spec = MotionSpring(dampingRatio = 0.7f, stiffness = 420f).spec<Float>()
        assertThat(spec.dampingRatio).isEqualTo(0.7f)
        assertThat(spec.stiffness).isEqualTo(420f)
    }

    @Test
    fun `a spring without overshoot keeps its stiffness`() {
        val bouncy = MotionSpring(dampingRatio = 0.8f, stiffness = 380f)
        assertThat(bouncy.withoutOvershoot()).isEqualTo(MotionSpring(dampingRatio = 1f, stiffness = 380f))
        val flat = MotionSpring(dampingRatio = 1f, stiffness = 1600f)
        assertThat(flat.withoutOvershoot()).isEqualTo(flat)
    }

    @Test
    fun `baseline glass is translucent and differs per mode`() {
        val light = baselineTheme.light.glass
        val dark = baselineTheme.dark.glass
        assertThat(light.tint.alpha).isLessThan(1f)
        assertThat(dark.tint.alpha).isLessThan(1f)
        assertThat(light.tint).isNotEqualTo(dark.tint)
    }

    @Test
    fun `baseline light and dark are distinct complete sets`() {
        val light = baselineTheme.light
        val dark = baselineTheme.dark
        assertThat(light.colors.background).isNotEqualTo(dark.colors.background)
        assertThat(light.colors.onBackground).isNotEqualTo(dark.colors.onBackground)
        assertThat(light.colors.accent).isNotEqualTo(dark.colors.accent)
        assertThat(light.typography).isEqualTo(dark.typography)
        assertThat(light.spacing).isEqualTo(dark.spacing)
    }
}
