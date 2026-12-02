package com.bksd.haptics

import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreHaptics.CHHapticEngine
import platform.CoreHaptics.CHHapticEvent
import platform.CoreHaptics.CHHapticEventParameter
import platform.CoreHaptics.CHHapticEventParameterIDHapticIntensity
import platform.CoreHaptics.CHHapticEventParameterIDHapticSharpness
import platform.CoreHaptics.CHHapticEventTypeHapticContinuous
import platform.CoreHaptics.CHHapticPattern
import platform.CoreHaptics.CHHapticPatternPlayerProtocol
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UISelectionFeedbackGenerator
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/** Haptics on UIKit's feedback generators and, for the hum, Core Haptics. */
public fun haptics(): Haptics = IosHaptics()

private const val HUM_INTENSITY = 0.35f
private const val HUM_SHARPNESS = 0.2f
private const val HUM_SECONDS = 30.0

@OptIn(ExperimentalForeignApi::class)
internal class IosHaptics : Haptics {
    private val selection = UISelectionFeedbackGenerator()
    private val soft = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleSoft)
    private val firm = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleRigid)
    private var engine: CHHapticEngine? = null
    private var player: CHHapticPatternPlayerProtocol? = null

    override val supportsHum: Boolean = CHHapticEngine.capabilitiesForHardware().supportsHaptics

    override fun play(effect: HapticEffect) {
        onMain {
            when (effect) {
                HapticEffect.Tick -> {
                    selection.selectionChanged()
                    selection.prepare()
                }

                HapticEffect.SoftTap -> {
                    soft.impactOccurred()
                    soft.prepare()
                }

                HapticEffect.FirmTap -> {
                    firm.impactOccurred()
                    firm.prepare()
                }
            }
        }
    }

    override fun startHum() {
        if (!supportsHum) return
        onMain {
            if (player != null) return@onMain
            val hapticEngine = engine ?: CHHapticEngine(andReturnError = null).also { engine = it }
            hapticEngine.startAndReturnError(null)
            val event =
                CHHapticEvent(
                    eventType = CHHapticEventTypeHapticContinuous,
                    parameters =
                        listOf(
                            CHHapticEventParameter(CHHapticEventParameterIDHapticIntensity, HUM_INTENSITY),
                            CHHapticEventParameter(CHHapticEventParameterIDHapticSharpness, HUM_SHARPNESS),
                        ),
                    relativeTime = 0.0,
                    duration = HUM_SECONDS,
                )
            val pattern = CHHapticPattern(events = listOf(event), parameters = emptyList<Any>(), error = null)
            player =
                hapticEngine.createPlayerWithPattern(pattern, null)?.also { created ->
                    created.startAtTime(0.0, null)
                }
        }
    }

    override fun stopHum() {
        onMain {
            player?.stopAtTime(0.0, null)
            player = null
            engine?.stopWithCompletionHandler(null)
        }
    }

    private fun onMain(block: () -> Unit) {
        dispatch_async(dispatch_get_main_queue(), block)
    }
}
