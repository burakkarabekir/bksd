package com.bksd.haptics

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class AndroidHapticPlanTest {
    private fun capabilities(
        apiLevel: Int,
        hasVibrator: Boolean = true,
        hasAmplitudeControl: Boolean = true,
        hasPrimitives: Boolean = true,
    ) = AndroidHapticCapabilities(apiLevel, hasVibrator, hasAmplitudeControl, hasPrimitives)

    @Test
    fun `no vibrator plays nothing`() {
        HapticEffect.entries.forEach { effect ->
            assertThat(androidPlan(effect, capabilities(apiLevel = 34, hasVibrator = false)))
                .isEqualTo(AndroidHapticPlan.None)
        }
        assertThat(supportsHum(capabilities(apiLevel = 34, hasVibrator = false))).isFalse()
    }

    @Test
    fun `primitives are used from api 30 when supported`() {
        val caps = capabilities(apiLevel = 30)
        assertThat(androidPlan(HapticEffect.Tick, caps))
            .isEqualTo(AndroidHapticPlan.Primitive(HapticPrimitive.Tick, 1f))
        assertThat(androidPlan(HapticEffect.SoftTap, caps))
            .isEqualTo(AndroidHapticPlan.Primitive(HapticPrimitive.Click, 0.5f))
        assertThat(androidPlan(HapticEffect.FirmTap, caps))
            .isEqualTo(AndroidHapticPlan.Primitive(HapticPrimitive.Click, 1f))
    }

    @Test
    fun `predefined effects are used without primitives and on api 29`() {
        listOf(capabilities(apiLevel = 33, hasPrimitives = false), capabilities(apiLevel = 29)).forEach { caps ->
            assertThat(androidPlan(HapticEffect.Tick, caps))
                .isEqualTo(AndroidHapticPlan.Predefined(PredefinedHaptic.Tick))
            assertThat(androidPlan(HapticEffect.SoftTap, caps))
                .isEqualTo(AndroidHapticPlan.Predefined(PredefinedHaptic.Click))
            assertThat(androidPlan(HapticEffect.FirmTap, caps))
                .isEqualTo(AndroidHapticPlan.Predefined(PredefinedHaptic.HeavyClick))
        }
    }

    @Test
    fun `old phones get one shots that grow with the effect`() {
        val caps = capabilities(apiLevel = 26, hasPrimitives = false)
        assertThat(androidPlan(HapticEffect.Tick, caps)).isEqualTo(AndroidHapticPlan.OneShot(5, 60))
        assertThat(androidPlan(HapticEffect.SoftTap, caps)).isEqualTo(AndroidHapticPlan.OneShot(12, 110))
        assertThat(androidPlan(HapticEffect.FirmTap, caps)).isEqualTo(AndroidHapticPlan.OneShot(20, 255))
    }

    @Test
    fun `old phones without amplitude control use the default strength`() {
        val caps = capabilities(apiLevel = 28, hasAmplitudeControl = false, hasPrimitives = false)
        assertThat(androidPlan(HapticEffect.SoftTap, caps))
            .isEqualTo(AndroidHapticPlan.OneShot(12, DEFAULT_AMPLITUDE))
    }

    @Test
    fun `the hum needs amplitude control`() {
        assertThat(supportsHum(capabilities(apiLevel = 34))).isTrue()
        assertThat(supportsHum(capabilities(apiLevel = 34, hasAmplitudeControl = false))).isFalse()
    }
}
