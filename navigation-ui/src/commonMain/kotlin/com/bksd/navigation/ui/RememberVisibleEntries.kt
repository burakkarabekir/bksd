package com.bksd.navigation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.bksd.navigation.AppRoot
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route

@Composable
internal fun rememberVisibleEntries(
    navigator: Navigator,
    root: AppRoot,
    provider: (Route) -> NavEntry<Route>,
    sharedDecorators: List<NavEntryDecorator<Route>>,
): List<NavEntry<Route>> {
    if (root != AppRoot.Main) {
        return key(root) { rememberStackEntries(navigator.backStack, provider, sharedDecorators) }
    }
    var visible = emptyList<NavEntry<Route>>()
    navigator.tabs.forEach { tab ->
        key(tab.id) {
            val entries = rememberStackEntries(navigator.stackOf(tab), provider, sharedDecorators)
            if (tab == navigator.selectedTab) visible = entries
        }
    }
    return visible
}

@Composable
private fun rememberStackEntries(
    stack: List<Route>,
    provider: (Route) -> NavEntry<Route>,
    sharedDecorators: List<NavEntryDecorator<Route>>,
): List<NavEntry<Route>> {
    val saveableState = rememberSaveableStateHolderNavEntryDecorator<Route>()
    val decorators = remember(saveableState, sharedDecorators) { listOf(saveableState) + sharedDecorators }
    return rememberDecoratedNavEntries(stack.map(provider), decorators)
}
