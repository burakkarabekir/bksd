package com.bksd.navigation.ui

import androidx.appstate.statestore.StateStore
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.baselineTheme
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
private data object SharedList : Route

@Serializable
private data class SharedDetail(
    val id: Int,
) : Route

@Serializable
private data object SharedLogin : Route

@OptIn(ExperimentalTestApi::class)
class SharedElementUiTest {
    private val registry =
        routeRegistry {
            route<SharedList>()
            route<SharedDetail>()
            route<SharedLogin>()
        }
    private val store =
        StateStore().apply {
            setState(OnboardingCompletedKey, true)
            setState(SessionKey, Session.LoggedIn(userId = "user-1"))
        }

    private fun ComposeUiTest.host(reduceMotion: Boolean): Navigator {
        lateinit var navigator: Navigator
        setContent {
            ProvideTheme(theme = baselineTheme, useDark = false, reduceMotion = reduceMotion) {
                navigator =
                    rememberNavigator(
                        registry,
                        store,
                        SharedList,
                        SharedLogin,
                        persistentListOf(Tab("list", SharedList)),
                    )
                NavHost(navigator = navigator) {
                    entry<SharedList> {
                        BasicText(text = "row 7", modifier = Modifier.sharedBounds(key = "item-7"))
                    }
                    entry<SharedDetail> { route ->
                        BasicText(
                            text = "page ${route.id}",
                            modifier = Modifier.sharedElement(key = "item-${route.id}"),
                        )
                    }
                    entry<SharedLogin> { BasicText(text = "login") }
                }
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

    private fun ComposeUiTest.roundTrip(reduceMotion: Boolean) {
        val navigator = host(reduceMotion)
        onNodeWithText("row 7").assertExists()
        navigator.navigate(SharedDetail(7))
        awaitText("page 7")
        awaitGone("row 7")
        navigator.back()
        awaitText("row 7")
        awaitGone("page 7")
    }

    @Test
    fun `tagged content settles on both screens of a round trip`() =
        runComposeUiTest { roundTrip(reduceMotion = false) }

    @Test
    fun `tagged content navigates with reduced motion`() = runComposeUiTest { roundTrip(reduceMotion = true) }

    @Test
    fun `tags do nothing outside a host`() =
        runComposeUiTest {
            setContent {
                BasicText(text = "alone", modifier = Modifier.sharedElement(key = "x").sharedBounds(key = "y"))
            }
            onNodeWithText("alone").assertExists()
        }
}
