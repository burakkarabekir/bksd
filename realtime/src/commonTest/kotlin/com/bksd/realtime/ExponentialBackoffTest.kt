package com.bksd.realtime

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import kotlin.random.Random
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private class FixedRandom(
    private val value: Double,
) : Random() {
    override fun nextBits(bitCount: Int): Int = 0

    override fun nextDouble(): Double = value
}

class ExponentialBackoffTest {
    @Test
    fun `waits double from two seconds to the thirty second cap without jitter`() {
        val policy = exponentialBackoff(jitter = 0.0)

        val waits = (1..6).map(policy::delayFor)

        assertThat(waits).isEqualTo(listOf(2.seconds, 4.seconds, 8.seconds, 16.seconds, 30.seconds, 30.seconds))
    }

    @Test
    fun `largest jitter shortens the capped wait by a fifth`() {
        val policy = exponentialBackoff(2.seconds, 2.0, 30.seconds, 0.2, FixedRandom(1.0))

        assertThat(policy.delayFor(10)).isEqualTo(24.seconds)
    }

    @Test
    fun `smallest jitter leaves the wait at its full length`() {
        val policy = exponentialBackoff(2.seconds, 2.0, 30.seconds, 0.2, FixedRandom(0.0))

        assertThat(policy.delayFor(10)).isEqualTo(30.seconds)
    }

    @Test
    fun `default jitter keeps every capped wait between 24 and 30 seconds`() {
        val policy = exponentialBackoff()

        repeat(200) {
            assertThat(policy.delayFor(10)).isBetween(24.seconds, 30.seconds)
        }
    }

    @Test
    fun `first wait is the initial delay`() {
        val policy = exponentialBackoff(initial = 5.seconds, max = 60.seconds, jitter = 0.0)

        assertThat(policy.delayFor(1)).isEqualTo(5.seconds)
    }

    @Test
    fun `a very large attempt stays at the cap`() {
        val policy = exponentialBackoff(jitter = 0.0)

        assertThat(policy.delayFor(Int.MAX_VALUE)).isEqualTo(30.seconds)
    }

    @Test
    fun `factor one keeps every wait at the initial delay`() {
        val policy = exponentialBackoff(factor = 1.0, jitter = 0.0)

        assertThat(policy.delayFor(7)).isEqualTo(2.seconds)
    }

    @Test
    fun `initial delay must be positive`() {
        assertFailure { exponentialBackoff(initial = Duration.ZERO) }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun `factor below one is refused`() {
        assertFailure { exponentialBackoff(factor = 0.5) }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun `cap below the initial delay is refused`() {
        assertFailure { exponentialBackoff(initial = 10.seconds, max = 5.seconds) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun `jitter outside zero to one is refused`() {
        assertFailure { exponentialBackoff(jitter = 1.5) }.isInstanceOf<IllegalArgumentException>()
        assertFailure { exponentialBackoff(jitter = -0.1) }.isInstanceOf<IllegalArgumentException>()
    }
}
