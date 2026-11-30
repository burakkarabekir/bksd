package com.bksd.navigation.testing

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isFalse
import com.bksd.navigation.Route
import kotlinx.serialization.Serializable
import kotlin.test.Test

@Serializable
private data object Start : Route

@Serializable
private data class Item(
    val id: Int,
) : Route

class FakeNavigatorTest {
    @Test
    fun `records calls and keeps a coherent stack`() {
        val navigator = FakeNavigator(initialStack = listOf(Start))

        navigator.navigate(Item(1))
        navigator.navigate(Item(2))
        navigator.back()
        navigator.handleDeepLink("bksd://product/3")

        assertThat(navigator.backStack).containsExactly(Start, Item(1))
        assertThat(navigator.operations).containsExactly(
            NavigatorOperation.Navigate(Item(1)),
            NavigatorOperation.Navigate(Item(2)),
            NavigatorOperation.Back,
            NavigatorOperation.HandleDeepLink("bksd://product/3"),
        )
    }

    @Test
    fun `back at the root reports not handled`() {
        assertThat(FakeNavigator(initialStack = listOf(Start)).back()).isFalse()
    }
}
