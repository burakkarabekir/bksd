package com.bksd.haptics

internal data class AndroidHapticCapabilities(
    val apiLevel: Int,
    val hasVibrator: Boolean,
    val hasAmplitudeControl: Boolean,
    val hasPrimitives: Boolean,
)

internal enum class HapticPrimitive { Tick, Click }

internal enum class PredefinedHaptic { Tick, Click, HeavyClick }

internal sealed interface AndroidHapticPlan {
    data object None : AndroidHapticPlan

    data class Primitive(
        val primitive: HapticPrimitive,
        val scale: Float,
    ) : AndroidHapticPlan

    data class Predefined(
        val effect: PredefinedHaptic,
    ) : AndroidHapticPlan

    data class OneShot(
        val millis: Long,
        val amplitude: Int,
    ) : AndroidHapticPlan
}

internal const val DEFAULT_AMPLITUDE = -1
internal const val HUM_AMPLITUDE = 40
internal const val HUM_SEGMENT_MILLIS = 1_000L
private const val API_PREDEFINED = 29
private const val API_PRIMITIVES = 30
private const val SOFT_SCALE = 0.5f
private const val FULL_SCALE = 1f

internal fun androidPlan(
    effect: HapticEffect,
    capabilities: AndroidHapticCapabilities,
): AndroidHapticPlan =
    when {
        !capabilities.hasVibrator -> AndroidHapticPlan.None
        capabilities.apiLevel >= API_PRIMITIVES && capabilities.hasPrimitives -> primitivePlan(effect)
        capabilities.apiLevel >= API_PREDEFINED -> predefinedPlan(effect)
        else -> oneShotPlan(effect, capabilities.hasAmplitudeControl)
    }

internal fun supportsHum(capabilities: AndroidHapticCapabilities): Boolean =
    capabilities.hasVibrator && capabilities.hasAmplitudeControl

private fun primitivePlan(effect: HapticEffect): AndroidHapticPlan =
    when (effect) {
        HapticEffect.Tick -> AndroidHapticPlan.Primitive(HapticPrimitive.Tick, FULL_SCALE)
        HapticEffect.SoftTap -> AndroidHapticPlan.Primitive(HapticPrimitive.Click, SOFT_SCALE)
        HapticEffect.FirmTap -> AndroidHapticPlan.Primitive(HapticPrimitive.Click, FULL_SCALE)
    }

private fun predefinedPlan(effect: HapticEffect): AndroidHapticPlan =
    when (effect) {
        HapticEffect.Tick -> AndroidHapticPlan.Predefined(PredefinedHaptic.Tick)
        HapticEffect.SoftTap -> AndroidHapticPlan.Predefined(PredefinedHaptic.Click)
        HapticEffect.FirmTap -> AndroidHapticPlan.Predefined(PredefinedHaptic.HeavyClick)
    }

@Suppress("MagicNumber")
private fun oneShotPlan(
    effect: HapticEffect,
    hasAmplitudeControl: Boolean,
): AndroidHapticPlan {
    fun amplitude(value: Int) = if (hasAmplitudeControl) value else DEFAULT_AMPLITUDE
    return when (effect) {
        HapticEffect.Tick -> AndroidHapticPlan.OneShot(millis = 5, amplitude = amplitude(60))
        HapticEffect.SoftTap -> AndroidHapticPlan.OneShot(millis = 12, amplitude = amplitude(110))
        HapticEffect.FirmTap -> AndroidHapticPlan.OneShot(millis = 20, amplitude = amplitude(255))
    }
}
