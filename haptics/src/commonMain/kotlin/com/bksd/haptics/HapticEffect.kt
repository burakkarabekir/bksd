package com.bksd.haptics

/** A named touch effect. Each maps to the platform's own primitive for that feel. */
public enum class HapticEffect {
    /** A very light click, for a step or a detent. */
    Tick,

    /** A gentle tap. */
    SoftTap,

    /** A short, strong tap that confirms an action. */
    FirmTap,
}
