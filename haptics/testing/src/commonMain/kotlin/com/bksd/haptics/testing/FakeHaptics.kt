package com.bksd.haptics.testing

import com.bksd.haptics.HapticEffect
import com.bksd.haptics.Haptics

/**
 * A [Haptics] that records calls instead of vibrating. With [supportsHum] false, starting the hum
 * records nothing, as on a phone that cannot play it.
 */
public class FakeHaptics(
    override val supportsHum: Boolean = true,
) : Haptics {
    private val recorded = mutableListOf<HapticCall>()

    /** Every call so far, in order. */
    public val calls: List<HapticCall> get() = recorded.toList()

    /** Whether the hum is running. */
    public var humming: Boolean = false
        private set

    override fun play(effect: HapticEffect) {
        recorded += HapticCall.Played(effect)
    }

    override fun startHum() {
        if (!supportsHum || humming) return
        humming = true
        recorded += HapticCall.HumStarted
    }

    override fun stopHum() {
        if (!humming) return
        humming = false
        recorded += HapticCall.HumStopped
    }

    /** Forgets the recorded calls; a running hum keeps running. */
    public fun clear() {
        recorded.clear()
    }
}
