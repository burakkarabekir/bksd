package com.bksd.foundation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertFailsWith

private data class TestFault(
    val code: Int,
) : Fault

private data class OtherFault(
    val reason: String,
) : Fault

private val fault = TestFault(code = 1)
private val success: Outcome<Int, TestFault> = Outcome.Success(42)
private val failure: Outcome<Int, TestFault> = Outcome.Failure(fault)

class OutcomeTest {
    @Test
    fun `success carries the value`() {
        val result: Int =
            when (success) {
                is Outcome.Success -> success.value
                is Outcome.Failure -> -1
            }
        assertThat(result).isEqualTo(42)
    }

    @Test
    fun `failure carries the typed error`() {
        val result: TestFault? =
            when (failure) {
                is Outcome.Success -> null
                is Outcome.Failure -> failure.error
            }
        assertThat(result).isEqualTo(fault)
    }

    @Test
    fun `empty outcome success carries unit`() {
        val empty: EmptyOutcome<TestFault> = Outcome.Success(Unit)
        assertThat(empty.getOrNull()).isEqualTo(Unit)
    }

    @Test
    fun `map transforms only success`() {
        assertThat(success.map { it * 2 }.getOrNull()).isEqualTo(84)
        assertThat(failure.map { it * 2 }).isSameInstanceAs(failure)
    }

    @Test
    fun `mapError transforms only failure`() {
        val mapped = failure.mapError { OtherFault(reason = "code ${it.code}") }
        assertThat(mapped).isEqualTo(Outcome.Failure(OtherFault(reason = "code 1")))
        assertThat(success.mapError { OtherFault(reason = "x") }).isSameInstanceAs(success)
    }

    @Test
    fun `flatMap chains on success`() {
        val chained = success.flatMap { Outcome.Success(it.toString()) }
        assertThat(chained.getOrNull()).isEqualTo("42")
    }

    @Test
    fun `flatMap short-circuits on failure`() {
        var invoked = false
        val chained =
            failure.flatMap {
                invoked = true
                Outcome.Success(it.toString())
            }
        assertThat(invoked).isFalse()
        assertThat(chained).isSameInstanceAs(failure)
    }

    @Test
    fun `recover replaces a failure with a success`() {
        val recovered: Outcome<Int, Nothing> = failure.recover { it.code * 100 }
        assertThat(recovered).isEqualTo(Outcome.Success(100))
        assertThat(success.recover { 0 }.getOrNull()).isEqualTo(42)
    }

    @Test
    fun `getOrElse falls back on failure`() {
        assertThat(failure.getOrElse { it.code * 10 }).isEqualTo(10)
        assertThat(success.getOrElse { 0 }).isEqualTo(42)
    }

    @Test
    fun `getOrNull returns null on failure`() {
        assertThat(failure.getOrNull()).isNull()
        assertThat(success.getOrNull()).isEqualTo(42)
    }

    @Test
    fun `zip of two successes combines both values`() {
        val other: Outcome<String, TestFault> = Outcome.Success("x")
        val zipped = success.zip(other) { a, b -> "$a$b" }
        assertThat(zipped.getOrNull()).isEqualTo("42x")
    }

    @Test
    fun `zip returns the first failure in argument order`() {
        var invoked = false
        val otherFailure: Outcome<String, TestFault> = Outcome.Failure(TestFault(code = 2))

        val receiverFails = failure.zip(Outcome.Success("x")) { _, _ -> invoked = true }
        val otherFails = success.zip(otherFailure) { _, _ -> invoked = true }

        assertThat(invoked).isFalse()
        assertThat(receiverFails).isSameInstanceAs(failure)
        assertThat(otherFails).isSameInstanceAs(otherFailure)
    }

    @Test
    fun `onSuccess runs only for success and returns the same outcome`() {
        var seen: Int? = null
        assertThat(success.onSuccess { seen = it }).isSameInstanceAs(success)
        assertThat(seen).isEqualTo(42)

        seen = null
        assertThat(failure.onSuccess { seen = it }).isSameInstanceAs(failure)
        assertThat(seen).isNull()
    }

    @Test
    fun `onFailure runs only for failure and returns the same outcome`() {
        var seen: TestFault? = null
        assertThat(failure.onFailure { seen = it }).isSameInstanceAs(failure)
        assertThat(seen).isEqualTo(fault)

        seen = null
        assertThat(success.onFailure { seen = it }).isSameInstanceAs(success)
        assertThat(seen).isNull()
    }

    @Test
    fun `lambda exceptions propagate unchanged`() {
        assertFailsWith<IllegalStateException> { success.map { error("boom") } }
        assertFailsWith<CancellationException> { success.map { throw CancellationException("cancelled") } }
        assertFailsWith<IllegalStateException> { failure.mapError { error("boom") } }
    }
}
