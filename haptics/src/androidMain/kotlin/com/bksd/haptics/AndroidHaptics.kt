package com.bksd.haptics

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Haptics on the device vibrator. Needs no permission declaration in the app. */
public fun haptics(context: Context): Haptics {
    val vibrator = systemVibrator(context.applicationContext)
    return AndroidHaptics(vibrator, capabilitiesOf(vibrator))
}

private fun systemVibrator(context: Context): Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

private fun capabilitiesOf(vibrator: Vibrator?): AndroidHapticCapabilities =
    AndroidHapticCapabilities(
        apiLevel = Build.VERSION.SDK_INT,
        hasVibrator = vibrator?.hasVibrator() == true,
        hasAmplitudeControl = vibrator?.hasAmplitudeControl() == true,
        hasPrimitives =
            vibrator != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                    VibrationEffect.Composition.PRIMITIVE_CLICK,
                ),
    )

internal class AndroidHaptics(
    private val vibrator: Vibrator?,
    private val capabilities: AndroidHapticCapabilities,
) : Haptics {
    private var humming = false

    override val supportsHum: Boolean = supportsHum(capabilities)

    override fun play(effect: HapticEffect) {
        val vibration = androidPlan(effect, capabilities).toVibrationEffect() ?: return
        vibrate(vibration)
    }

    override fun startHum() {
        if (!supportsHum || humming) return
        humming = true
        vibrate(
            VibrationEffect.createWaveform(longArrayOf(HUM_SEGMENT_MILLIS), intArrayOf(HUM_AMPLITUDE), 0),
        )
    }

    override fun stopHum() {
        if (!humming) return
        humming = false
        vibrator?.cancel()
    }

    private fun vibrate(effect: VibrationEffect) {
        val target = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            target.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        } else {
            val attributes =
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            @Suppress("DEPRECATION")
            target.vibrate(effect, attributes)
        }
    }

    private fun AndroidHapticPlan.toVibrationEffect(): VibrationEffect? =
        when (this) {
            AndroidHapticPlan.None -> {
                null
            }

            is AndroidHapticPlan.OneShot -> {
                VibrationEffect.createOneShot(millis, amplitude)
            }

            is AndroidHapticPlan.Predefined -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    VibrationEffect.createPredefined(
                        when (effect) {
                            PredefinedHaptic.Tick -> VibrationEffect.EFFECT_TICK
                            PredefinedHaptic.Click -> VibrationEffect.EFFECT_CLICK
                            PredefinedHaptic.HeavyClick -> VibrationEffect.EFFECT_HEAVY_CLICK
                        },
                    )
                } else {
                    null
                }
            }

            is AndroidHapticPlan.Primitive -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    VibrationEffect
                        .startComposition()
                        .addPrimitive(
                            when (primitive) {
                                HapticPrimitive.Tick -> VibrationEffect.Composition.PRIMITIVE_TICK
                                HapticPrimitive.Click -> VibrationEffect.Composition.PRIMITIVE_CLICK
                            },
                            scale,
                        ).compose()
                } else {
                    null
                }
            }
        }
}
