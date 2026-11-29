package com.bksd.foundation.coroutines

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class DispatcherProviderTest {

    @Test
    fun `default provider exposes distinct main io and default dispatchers`() {
        val provider = DispatcherProvider()
        assertThat(provider.io).isNotSameInstanceAs(provider.default)
        assertThat(provider.main).isNotSameInstanceAs(provider.io)
        assertThat(provider.main).isNotSameInstanceAs(provider.default)
    }

    @Test
    fun `provider backed by a test dispatcher controls dispatched work`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            val provider =
                object : DispatcherProvider {
                    override val main: CoroutineDispatcher get() = testDispatcher
                    override val io: CoroutineDispatcher get() = testDispatcher
                    override val default: CoroutineDispatcher get() = testDispatcher
                }

            var ran = false
            launch(provider.io) { ran = true }

            assertThat(ran).isFalse()
            testScheduler.advanceUntilIdle()
            assertThat(ran).isTrue()
        }
}
