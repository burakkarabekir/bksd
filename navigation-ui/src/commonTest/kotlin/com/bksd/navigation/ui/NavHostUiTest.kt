package com.bksd.navigation.ui

import androidx.appstate.statestore.StateStore
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation3.scene.DialogSceneStrategy
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route
import com.bksd.navigation.Tab
import com.bksd.navigation.rememberNavigator
import com.bksd.navigation.routeRegistry
import com.bksd.state.OnboardingCompletedKey
import com.bksd.state.Session
import com.bksd.state.SessionKey
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable
import kotlin.test.Test

@Serializable
private data object Home : Route

@Serializable
private data object Settings : Route

@Serializable
private data class Detail(
    val id: Int,
) : Route

@Serializable
private data object Confirm : Route

@Serializable
private data object Info : Route

@Serializable
private data object Login : Route

private val homeTab = Tab("home", Home)
private val settingsTab = Tab("settings", Settings)

@OptIn(ExperimentalTestApi::class)
class NavHostUiTest {
    private val registry =
        routeRegistry {
            route<Home>()
            route<Settings>()
            route<Detail>()
            route<Confirm>()
            route<Info>()
            route<Login>()
        }
    private val store =
        StateStore().apply {
            setState(OnboardingCompletedKey, true)
            setState(SessionKey, Session.LoggedIn(userId = "user-1"))
        }

    private fun ComposeUiTest.host(): Navigator {
        lateinit var navigator: Navigator
        setContent {
            navigator = rememberNavigator(registry, store, Home, Login, persistentListOf(homeTab, settingsTab))
            Column {
                NavHost(navigator = navigator, modifier = Modifier.weight(1f)) {
                    entry<Home> {
                        var count by rememberSaveable { mutableStateOf(0) }
                        Column {
                            BasicText(text = "home screen")
                            BasicText(text = "count=$count", modifier = Modifier.clickable { count++ })
                        }
                    }
                    entry<Settings> { BasicText(text = "settings screen") }
                    entry<Detail> { route -> BasicText(text = "detail ${route.id}") }
                    entry<Confirm>(metadata = DialogSceneStrategy.dialog()) { BasicText(text = "confirm dialog") }
                    entry<Info>(metadata = SheetSceneStrategy.sheet()) { BasicText(text = "info sheet") }
                    entry<Login> { BasicText(text = "login screen") }
                }
                TabBar(navigator = navigator, label = { tab -> "${tab.id} tab" }) { _, _ -> }
            }
        }
        waitForIdle()
        return navigator
    }

    private fun ComposeUiTest.awaitText(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.awaitGone(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun `push shows the new screen and back returns`() =
        runComposeUiTest {
            val navigator = host()
            onNodeWithText("home screen").assertExists()
            navigator.navigate(Detail(3))
            awaitText("detail 3")
            navigator.back()
            awaitText("home screen")
            awaitGone("detail 3")
        }

    @Test
    fun `tab round trip keeps saved screen state`() =
        runComposeUiTest {
            val navigator = host()
            onNodeWithText("count=0").performClick()
            awaitText("count=1")
            onNodeWithText("settings tab").performClick()
            awaitText("settings screen")
            assertThat(navigator.selectedTab).isEqualTo(settingsTab)
            onNodeWithText("home tab").performClick()
            awaitText("count=1")
        }

    @Test
    fun `dialog route shows over its parent`() =
        runComposeUiTest {
            val navigator = host()
            navigator.navigate(Confirm)
            awaitText("confirm dialog")
            onNodeWithText("home screen").assertIsDisplayed()
        }

    @Test
    fun `sheet route shows over its parent and the scrim dismisses it`() =
        runComposeUiTest {
            val navigator = host()
            navigator.navigate(Info)
            awaitText("info sheet")
            onNodeWithText("home screen").assertIsDisplayed()
            onNodeWithText("home tab").assertIsDisplayed()
            onNodeWithTag(SHEET_SCRIM_TAG).performClick()
            waitUntil(timeoutMillis = 5_000) { navigator.backStack.size == 1 }
            awaitGone("info sheet")
        }

    @Test
    fun `logging out shows the auth root`() =
        runComposeUiTest {
            host()
            store.setState(SessionKey, Session.LoggedOut)
            awaitText("login screen")
            store.setState(SessionKey, Session.LoggedIn(userId = "user-2"))
            awaitText("home screen")
            store.setState(SessionKey, Session.LoggedOut)
            awaitText("login screen")
        }

    @Test
    fun `logging out from a dialog route shows the auth root`() =
        runComposeUiTest {
            val navigator = host()
            store.setState(SessionKey, Session.LoggedOut)
            awaitText("login screen")
            store.setState(SessionKey, Session.LoggedIn(userId = "user-2"))
            awaitText("home screen")
            navigator.selectTab(settingsTab)
            awaitText("settings screen")
            navigator.navigate(Confirm)
            awaitText("confirm dialog")
            store.setState(SessionKey, Session.LoggedOut)
            awaitText("login screen")
        }
}
