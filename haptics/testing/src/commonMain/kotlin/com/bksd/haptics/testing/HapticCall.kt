package com.bksd.haptics.testing

import com.bksd.haptics.HapticEffect

/** What a [FakeHaptics] was asked to do. */
public sealed interface HapticCall {
    /** [effect] was played. */
    public data class Played(
        public val effect: HapticEffect,
    ) : HapticCall

    /** The hum was started. */
    public data object HumStarted : HapticCall

    /** The hum was stopped. */
    public data object HumStopped : HapticCall
}
