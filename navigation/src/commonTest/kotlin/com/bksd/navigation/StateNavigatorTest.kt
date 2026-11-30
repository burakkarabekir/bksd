package com.bksd.navigation

import androidx.appstate.statestore.StateStore
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bksd.state.OnboardingCompletedKey
import com.bksd.state.Session
import com.bksd.state.SessionKey
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class StateNavigatorTest {
    private val registry =
        routeRegistry {
            route<Welcome>()
            route<Login>()
            route<Home>()
            route<Settings>()
            route<Detail>()
            route<Account>()
        }
    private val store = StateStore()
    private val time = TestTimeSource()
    private val navigator =
        StateNavigator(NavStacks.initial(Welcome, Login, testTabs), registry, store, testTabs, Welcome, Login, time)

    private fun completeOnboarding() = store.setState(OnboardingCompletedKey, true)

    private fun logIn() {
        completeOnboarding()
        store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
    }

    private fun push(route: Route): Boolean {
        time += 1.seconds
        return navigator.navigate(route)
    }

    @Test
    fun `root follows onboarding then session`() {
        assertThat(navigator.root).isEqualTo(AppRoot.Onboarding)
        assertThat(navigator.backStack).containsExactly(Welcome)
        completeOnboarding()
        assertThat(navigator.root).isEqualTo(AppRoot.Auth)
        assertThat(navigator.backStack).containsExactly(Login)
        store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
        assertThat(navigator.root).isEqualTo(AppRoot.Main)
        assertThat(navigator.backStack).containsExactly(Home)
    }

    @Test
    fun `logging out resets main`() {
        logIn()
        push(Detail(1))
        store.setState(SessionKey, Session.LoggedOut)
        navigator.onRootChanged(AppRoot.Main, AppRoot.Auth)
        logIn()
        navigator.onRootChanged(AppRoot.Auth, AppRoot.Main)
        assertThat(navigator.backStack).containsExactly(Home)
    }

    @Test
    fun `tab stacks survive switching and reselect pops to root`() {
        logIn()
        push(Detail(1))
        navigator.selectTab(settingsTab)
        assertThat(navigator.backStack).containsExactly(Settings)
        navigator.selectTab(homeTab)
        assertThat(navigator.backStack).containsExactly(Home, Detail(1))
        navigator.selectTab(homeTab)
        assertThat(navigator.backStack).containsExactly(Home)
    }

    @Test
    fun `a hidden tab's stack stays readable`() {
        logIn()
        push(Detail(1))
        navigator.selectTab(settingsTab)
        assertThat(navigator.stackOf(homeTab)).containsExactly(Home, Detail(1))
        assertThat(navigator.stackOf(settingsTab)).containsExactly(Settings)
    }

    @Test
    fun `back returns to the start tab then reports not handled`() {
        logIn()
        navigator.selectTab(settingsTab)
        assertThat(navigator.back()).isTrue()
        assertThat(navigator.selectedTab).isEqualTo(homeTab)
        assertThat(navigator.back()).isFalse()
    }

    @Test
    fun `back pops before switching tabs`() {
        logIn()
        push(Detail(1))
        assertThat(navigator.back()).isTrue()
        assertThat(navigator.backStack).containsExactly(Home)
    }

    @Test
    fun `guard refuses protected routes while logged out`() {
        completeOnboarding()
        assertThat(push(Account)).isFalse()
        assertThat(navigator.backStack).containsExactly(Login)
        store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
        assertThat(push(Account)).isTrue()
    }

    @Test
    fun `pushing the top route again is a no-op`() {
        logIn()
        push(Detail(1))
        assertThat(push(Detail(1))).isFalse()
        assertThat(navigator.backStack).containsExactly(Home, Detail(1))
    }

    @Test
    fun `double tap within the window pushes once`() {
        logIn()
        push(Detail(1))
        assertThat(navigator.navigate(Detail(2))).isFalse()
        time += DOUBLE_TAP_WINDOW - 1.milliseconds
        assertThat(navigator.navigate(Detail(2))).isFalse()
        time += 1.milliseconds
        assertThat(navigator.navigate(Detail(2))).isTrue()
        assertThat(navigator.backStack).containsExactly(Home, Detail(1), Detail(2))
    }

    @Test
    fun `popUpTo trims exclusively or inclusively but never empties`() {
        logIn()
        push(Detail(1))
        push(Detail(2))
        push(Detail(3))
        assertThat(navigator.popUpTo(Detail(2))).isTrue()
        assertThat(navigator.backStack).containsExactly(Home, Detail(1), Detail(2))
        assertThat(navigator.popUpTo(Detail(1), inclusive = true)).isTrue()
        assertThat(navigator.backStack).containsExactly(Home)
        assertThat(navigator.popUpTo(Home, inclusive = true)).isFalse()
        assertThat(navigator.popUpTo(Detail(9))).isFalse()
    }

    @Test
    fun `replaceStack leaves only the route`() {
        logIn()
        push(Detail(1))
        navigator.replaceStack(Settings)
        assertThat(navigator.backStack).containsExactly(Settings)
    }

    @Test
    fun `stacks round-trip through the registry serializers`() {
        val stacks = NavStacks.initial(Welcome, Login, testTabs)
        stacks.tabStacks.getValue(homeTab.id).add(Detail(4))
        stacks.selectedTabId = settingsTab.id
        val json = Json { serializersModule = registry.serializersModule }

        val restored = json.decodeFromString(NavStacksSerializer, json.encodeToString(NavStacksSerializer, stacks))

        assertThat(restored.onboarding.toList()).containsExactly(Welcome)
        assertThat(restored.auth.toList()).containsExactly(Login)
        assertThat(restored.tabStacks.getValue(homeTab.id).toList()).containsExactly(Home, Detail(4))
        assertThat(restored.tabStacks.getValue(settingsTab.id).toList()).containsExactly(Settings)
        assertThat(restored.selectedTabId).isEqualTo(settingsTab.id)
    }
}
