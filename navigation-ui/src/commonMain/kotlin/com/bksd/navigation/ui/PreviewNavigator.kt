package com.bksd.navigation.ui

import com.bksd.navigation.AppRoot
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route
import com.bksd.navigation.Tab

internal data class PreviewRoute(
    val name: String,
) : Route

internal class PreviewNavigator(
    override val tabs: List<Tab> = listOf(Tab("home", PreviewRoute("Home")), Tab("settings", PreviewRoute("Settings"))),
) : Navigator {
    override val root: AppRoot = AppRoot.Main
    override val selectedTab: Tab? = tabs.firstOrNull()
    override val backStack: List<Route> = listOfNotNull(selectedTab?.root)

    override fun stackOf(tab: Tab): List<Route> = listOf(tab.root)

    override fun navigate(route: Route): Boolean = false

    override fun back(): Boolean = false

    override fun popUpTo(
        route: Route,
        inclusive: Boolean,
    ): Boolean = false

    override fun replaceStack(route: Route) = Unit

    override fun selectTab(tab: Tab) = Unit

    override fun handleDeepLink(uri: String): Boolean = false
}
