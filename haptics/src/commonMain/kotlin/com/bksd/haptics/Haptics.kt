package com.bksd.haptics

/**
 * Touch feedback. Calls return at once and never fail: on a device that cannot play something,
 * or with the system's touch feedback off, they do nothing.
 */
public interface Haptics {
    /** Whether this device can play the soft continuous hum. */
    public val supportsHum: Boolean

    /** Plays [effect] once. */
    public fun play(effect: HapticEffect)

    /**
     * Starts the soft continuous hum; does nothing if it is running or unsupported. Always pair it
     * with [stopHum]. On iOS the hum ends by itself after 30 seconds.
     */
    public fun startHum()

    /** Stops the hum; does nothing if it is not running. */
    public fun stopHum()
}
