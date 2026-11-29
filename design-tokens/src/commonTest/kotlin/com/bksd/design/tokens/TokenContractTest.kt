package com.bksd.design.tokens

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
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
