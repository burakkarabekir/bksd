package com.bksd.realtime

import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** How long to wait before a reconnect attempt. */
public fun interface BackoffPolicy {
    /**
     * The wait before the attempt that follows [attempt] failures in a row; [attempt] starts
     * at 1. Called once per wait, on the connection's own coroutine; must not block.
     */
    public fun delayFor(attempt: Int): Duration
}

/**
 * A [BackoffPolicy] that waits [initial] after the first failure and multiplies by [factor] for
 * each further one, never more than [max]. [jitter], from 0.0 to 1.0, shortens each wait by a
 * random share of up to that fraction, so clients that failed together do not retry together.
 * The defaults give about 2, 4, 8, 16, 30, 30 seconds, each shortened by up to 20%.
 *
 * Throws [IllegalArgumentException] when [initial] is not positive, [factor] is below 1.0,
 * [max] is below [initial] or [jitter] is outside 0.0 to 1.0.
 */
public fun exponentialBackoff(
    initial: Duration = 2.seconds,
    factor: Double = 2.0,
    max: Duration = 30.seconds,
    jitter: Double = 0.2,
): BackoffPolicy = exponentialBackoff(initial, factor, max, jitter, Random.Default)

internal fun exponentialBackoff(
    initial: Duration,
    factor: Double,
    max: Duration,
    jitter: Double,
    random: Random,
): BackoffPolicy {
    require(initial > Duration.ZERO) { "initial must be positive, was $initial" }
    require(factor >= 1.0) { "factor must be at least 1.0, was $factor" }
    require(max >= initial) { "max ($max) must not be below initial ($initial)" }
    require(jitter in 0.0..1.0) { "jitter must be between 0.0 and 1.0, was $jitter" }
    return BackoffPolicy { attempt ->
        val exponent = (attempt - 1).coerceAtLeast(0)
        val uncapped = initial * factor.pow(exponent)
        val capped = if (uncapped.isFinite() && uncapped < max) uncapped else max
        capped * (1.0 - random.nextDouble() * jitter)
    }
}
