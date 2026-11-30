package com.bksd.navigation.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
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

/**
 * Renders [navigator]. Each tab's entries are decorated separately, so a tab's saved screen
 * state survives switching tabs; root and tab switches are instant, pushes and pops use the
 * theme's motion tokens. Dialog routes use `DialogSceneStrategy.dialog()` metadata, sheet
 * routes `SheetSceneStrategy.sheet()`. Nav3's result bus is installed for typed results.
 * Back on a non-start tab's root selects the start tab.
 */
@Composable
public fun NavHost(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    entryProvider: EntryProviderScope<Route>.() -> Unit,
) {
    val provider = remember(entryProvider) { entryProvider(builder = entryProvider) }
    val saveableState = rememberSaveableStateHolderNavEntryDecorator<Route>()
    val results = rememberResultEventBusNavEntryDecorator<Route>()
    val decorators = remember(saveableState, results) { listOf(saveableState, results) }
    val sceneStrategies =
        remember { listOf(DialogSceneStrategy<Route>(), SheetSceneStrategy(), SinglePaneSceneStrategy()) }
    val motion = Tokens.motion
    val push = remember(motion) { pushTransition(motion) }
    val pop = remember(motion) { popTransition(motion) }

    val root = navigator.root
    val visibleEntries = visibleDecoratedEntries(navigator, root, provider, decorators)

    key(root, navigator.selectedTab?.id) {
        NavDisplay<Route>(
            entries = visibleEntries,
            modifier = modifier,
            sceneStrategies = sceneStrategies,
            transitionSpec = push,
            popTransitionSpec = pop,
            predictivePopTransitionSpec = { _ -> pop() },
            onBack = { navigator.back() },
        )
    }

    val startTab = navigator.tabs.firstOrNull()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled =
            root == AppRoot.Main && navigator.backStack.size == 1 && navigator.selectedTab != startTab,
        onBackCompleted = { navigator.back() },
    )
}

@Composable
private fun visibleDecoratedEntries(
    navigator: Navigator,
    root: AppRoot,
    provider: (Route) -> NavEntry<Route>,
    decorators: List<androidx.navigation3.runtime.NavEntryDecorator<Route>>,
): List<NavEntry<Route>> {
    if (root != AppRoot.Main) {
        return key(root) { rememberDecoratedNavEntries(navigator.backStack.map(provider), decorators) }
    }
    var visible = emptyList<NavEntry<Route>>()
    navigator.tabs.forEach { tab ->
        key(tab.id) {
            val decorated = rememberDecoratedNavEntries(navigator.stackOf(tab).map(provider), decorators)
            if (tab == navigator.selectedTab) visible = decorated
        }
    }
    return visible
}

@Preview
@Composable
private fun NavHostPreview() {
    NavHost(navigator = remember { PreviewNavigator() }) {
        entry<PreviewRoute> { route -> BasicText(text = route.name) }
    }
}
