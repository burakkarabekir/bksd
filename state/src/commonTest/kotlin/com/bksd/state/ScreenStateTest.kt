package com.bksd.state

import androidx.appstate.transform.testing.transformTest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.foundation.testing.TestDispatcherProvider
import kotlin.test.Test

class ScreenStateTest {

    @Test
    fun `produced state follows its inputs`() =
        transformTest {
            var source by mutableStateOf(0)
            val provider = TestDispatcherProvider(testDispatcher)

            val state =
                screenState(initialValue = 0, scope = backgroundScope, dispatcherProvider = provider) {
                    source * 2
                }

            advance()
            assertThat(state.value).isEqualTo(0)

            source = 3
            advance()
            assertThat(state.value).isEqualTo(6)
        }

    @Test
    fun `updates compute only when the test dispatcher runs`() =
        transformTest {
            var source by mutableStateOf(1)
            val provider = TestDispatcherProvider(testDispatcher)

            val state =
                screenState(initialValue = 0, scope = backgroundScope, dispatcherProvider = provider) {
                    source
                }

            advance()
            source = 5
            assertThat(state.value).isEqualTo(1)

            advance()
            assertThat(state.value).isEqualTo(5)
        }
}
