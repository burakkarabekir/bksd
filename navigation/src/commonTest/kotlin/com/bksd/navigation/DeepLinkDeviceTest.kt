package com.bksd.navigation

import androidx.appstate.statestore.StateStore
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.bksd.state.OnboardingCompletedKey
import com.bksd.state.PendingDeepLinkKey
import com.bksd.state.Session
import com.bksd.state.SessionKey
import kotlin.test.Test

class DeepLinkDeviceTest {
    private val registry =
        routeRegistry {
            route<Welcome>()
            route<Login>()
            route<Home>()
            route<Settings>("bksd://settings")
            route<Detail>("bksd://product/{id}") { listOf(Home, it) }
            route<Featured>("bksd://product/featured") { listOf(Home, it) }
        }
    private val store = StateStore()
    private val navigator =
        StateNavigator(NavStacks.initial(Welcome, Login, testTabs), registry, store, testTabs, Welcome, Login)

    private fun logIn() {
        store.setState(OnboardingCompletedKey, true)
        store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
    }

    @Test
    fun `placeholder decodes the route and builds its stack`() {
        assertThat(registry.match("bksd://product/7")).isEqualTo(listOf(Home, Detail(7)))
    }

    @Test
    fun `the most specific pattern wins`() {
        assertThat(registry.match("bksd://product/featured")).isEqualTo(listOf(Home, Featured))
    }

    @Test
    fun `unmatched links are not handled`() {
        assertThat(registry.match("bksd://nowhere")).isNull()
        logIn()
        assertThat(navigator.handleDeepLink("bksd://nowhere")).isFalse()
    }

    @Test
    fun `a link outside main is stored then replayed and cleared`() {
        store.setState(OnboardingCompletedKey, true)
        assertThat(navigator.handleDeepLink("bksd://product/7")).isTrue()
        assertThat(store.getState(PendingDeepLinkKey).value).isEqualTo("bksd://product/7")
        assertThat(navigator.backStack).containsExactly(Login)

        store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
        navigator.onRootChanged(AppRoot.Auth, AppRoot.Main)

        assertThat(navigator.backStack).containsExactly(Home, Detail(7))
        assertThat(store.getState(PendingDeepLinkKey).value).isEqualTo("")
    }

    @Test
    fun `a link in main selects the owning tab`() {
        logIn()
        navigator.selectTab(settingsTab)
        assertThat(navigator.handleDeepLink("bksd://product/7")).isTrue()
        assertThat(navigator.selectedTab).isEqualTo(homeTab)
        assertThat(navigator.backStack).containsExactly(Home, Detail(7))
    }
}
