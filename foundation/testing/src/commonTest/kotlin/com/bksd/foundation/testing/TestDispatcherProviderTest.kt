package com.bksd.foundation.testing

import assertk.assertThat
import assertk.assertions.isSameInstanceAs
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test

class TestDispatcherProviderTest {
    @Test
    fun `main io and default all return the supplied dispatcher`() {
        val dispatcher = StandardTestDispatcher()
        val provider = TestDispatcherProvider(dispatcher)

        assertThat(provider.main).isSameInstanceAs(dispatcher)
        assertThat(provider.io).isSameInstanceAs(dispatcher)
        assertThat(provider.default).isSameInstanceAs(dispatcher)
    }
}
