package com.bksd.haptics.testing

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bksd.haptics.HapticEffect
import kotlin.test.Test

class FakeHapticsTest {
    @Test
    fun `calls are recorded in order`() {
        val haptics = FakeHaptics()
        haptics.play(HapticEffect.Tick)
        haptics.startHum()
        haptics.stopHum()
        haptics.play(HapticEffect.FirmTap)
        assertThat(haptics.calls).containsExactly(
            HapticCall.Played(HapticEffect.Tick),
            HapticCall.HumStarted,
            HapticCall.HumStopped,
            HapticCall.Played(HapticEffect.FirmTap),
        )
    }

    @Test
    fun `starting twice and stopping twice record once each`() {
        val haptics = FakeHaptics()
        haptics.startHum()
        haptics.startHum()
        assertThat(haptics.humming).isTrue()
        haptics.stopHum()
        haptics.stopHum()
        assertThat(haptics.humming).isFalse()
        assertThat(haptics.calls).containsExactly(HapticCall.HumStarted, HapticCall.HumStopped)
    }

    @Test
    fun `an unsupported hum records nothing`() {
        val haptics = FakeHaptics(supportsHum = false)
        haptics.startHum()
        haptics.stopHum()
        assertThat(haptics.humming).isFalse()
        assertThat(haptics.calls).isEmpty()
    }

    @Test
    fun `clear forgets the record`() {
        val haptics = FakeHaptics()
        haptics.play(HapticEffect.SoftTap)
        haptics.clear()
        assertThat(haptics.calls).isEmpty()
    }
}
