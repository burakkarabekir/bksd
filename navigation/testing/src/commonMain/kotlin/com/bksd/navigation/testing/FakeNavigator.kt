package com.bksd.navigation.testing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bksd.navigation.AppRoot
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route
import com.bksd.navigation.Tab

/**
 * A [Navigator] for tests: records every call in [operations] and keeps a simple, coherent
 * back stack (no guards, tabs share one stack). [root] and [selectedTab] are settable, and
 * [deepLinkResult] decides what [handleDeepLink] returns.
 */
public class FakeNavigator(
    root: AppRoot = AppRoot.Main,
    override val tabs: List<Tab> = emptyList(),
    initialStack: List<Route> = emptyList(),
    public var deepLinkResult: Boolean = true,
) : Navigator {
    private val stack = mutableStateListOf<Route>().apply { addAll(initialStack) }
    private val recorded = mutableListOf<NavigatorOperation>()

    override var root: AppRoot by mutableStateOf(root)
    override var selectedTab: Tab? by mutableStateOf(tabs.firstOrNull())
    override val backStack: List<Route> get() = stack

    override fun stackOf(tab: Tab): List<Route> = stack

    /** Every call, in order. */
    public val operations: List<NavigatorOperation> get() = recorded.toList()

    override fun navigate(route: Route): Boolean {
        recorded += NavigatorOperation.Navigate(route)
        stack += route
        return true
    }

    override fun back(): Boolean {
        recorded += NavigatorOperation.Back
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    override fun popUpTo(
        route: Route,
        inclusive: Boolean,
    ): Boolean {
        recorded += NavigatorOperation.PopUpTo(route, inclusive)
        val index = stack.lastIndexOf(route)
        if (index < 0) return false
        val keep = if (inclusive) index else index + 1
        while (stack.size > keep) stack.removeAt(stack.lastIndex)
        return true
    }

    override fun replaceStack(route: Route) {
        recorded += NavigatorOperation.ReplaceStack(route)
        stack.clear()
        stack += route
    }

    override fun selectTab(tab: Tab) {
        recorded += NavigatorOperation.SelectTab(tab)
        selectedTab = tab
    }

    override fun handleDeepLink(uri: String): Boolean {
        recorded += NavigatorOperation.HandleDeepLink(uri)
        return deepLinkResult
    }
}
