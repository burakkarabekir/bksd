package com.bksd.navigation.ui

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.bksd.design.tokens.Tokens
import com.bksd.navigation.AppRoot
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route

private const val SWITCH_START_SCALE = 0.98f

/**
 * Renders [navigator] inside its own box, so overlay routes stack over the screen within
 * [modifier]'s bounds. Each tab and each root keeps its own saved-state holder, so a tab's
 * screen state survives switching tabs and equal routes in two tabs never collide. Root
 * and tab switches fade the new
 * content in; pushes and pops slide on the theme's spring tokens, and a back gesture previews
 * the pop by shrinking the screen being left. Elements tagged with [sharedElement] or
 * [sharedBounds] under the same key on two screens move between them. Dialog
 * routes use `DialogSceneStrategy.dialog()` metadata, sheet routes
 * `SheetSceneStrategy.sheet()`. Nav3's result bus is installed for typed results. Back on a
 * non-start tab's root selects the start tab.
 */
@Composable
public fun NavHost(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    entryProvider: EntryProviderScope<Route>.() -> Unit,
) {
    val provider = remember(entryProvider) { entryProvider(builder = entryProvider) }
    val results = rememberResultEventBusNavEntryDecorator<Route>()
    val sharedDecorators = remember(results) { listOf(results) }
    val sceneStrategies =
        remember { listOf(DialogSceneStrategy<Route>(), SheetSceneStrategy(), SinglePaneSceneStrategy()) }
    val motion = Tokens.motion
    val push = remember(motion) { pushTransition(motion) }
    val pop = remember(motion) { popTransition(motion) }
    val predictivePop = remember(motion) { predictivePopTransition(motion) }

    val root = navigator.root
    val visibleEntries = rememberVisibleEntries(navigator, root, provider, sharedDecorators)
    val displayKey = if (root == AppRoot.Main) navigator.selectedTab?.id else null

    val firstDisplay = remember { booleanArrayOf(true) }
    SharedTransitionLayout(modifier = modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            key(root, displayKey) {
                val entrance = remember { Animatable(if (firstDisplay[0]) 1f else 0f) }
                LaunchedEffect(Unit) {
                    firstDisplay[0] = false
                    entrance.animateTo(1f, motion.defaultEffects.spec())
                }
                NavDisplay<Route>(
                    entries = visibleEntries,
                    modifier =
                        Modifier.fillMaxSize().graphicsLayer {
                            alpha = entrance.value
                            val scale = SWITCH_START_SCALE + (1f - SWITCH_START_SCALE) * entrance.value
                            scaleX = scale
                            scaleY = scale
                        },
                    sceneStrategies = sceneStrategies,
                    transitionSpec = push,
                    popTransitionSpec = pop,
                    predictivePopTransitionSpec = { _ -> predictivePop() },
                    onBack = { navigator.back() },
                )
            }
        }
    }

    val startTab = navigator.tabs.firstOrNull()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled =
            root == AppRoot.Main && navigator.backStack.size == 1 && navigator.selectedTab != startTab,
        onBackCompleted = { navigator.back() },
    )
}

@Preview
@Composable
private fun NavHostPreview() {
    NavHost(navigator = remember { PreviewNavigator() }) {
        entry<PreviewRoute> { route -> BasicText(text = route.name) }
    }
}
