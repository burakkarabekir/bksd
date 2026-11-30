package com.bksd.navigation

import androidx.compose.runtime.Stable

/**
 * The navigation operations screens depend on. Every property is snapshot-observable.
 * Create the real one with [rememberNavigator]; test with `FakeNavigator`.
 */
@Stable
public interface Navigator {
    /** The active root tree, derived from session state. */
    public val root: AppRoot

    /** The visible back stack: the root's stack, or the selected tab's stack in main. */
    public val backStack: List<Route>

    /** The main root's tabs, in order; the first is the start tab. */
    public val tabs: List<Tab>

    /** The selected tab in main. */
    public val selectedTab: Tab?

    /** [tab]'s back stack, shown or not; hosts use it to keep hidden tabs' screen state. */
    public fun stackOf(tab: Tab): List<Route>

    /**
     * Pushes [route] onto the visible stack. Returns false when the push is refused: the
     * route requires auth while logged out, it is already on top, or the previous accepted
     * push happened within the double-tap window.
     */
    public fun navigate(route: Route): Boolean

    /**
     * Pops the visible stack; at a non-start tab's root selects the start tab. Returns false
     * when nothing was handled, so the platform should exit.
     */
    public fun back(): Boolean

    /** Pops the visible stack down to the last [route] (removing it too when [inclusive]); never empties it. */
    public fun popUpTo(
        route: Route,
        inclusive: Boolean = false,
    ): Boolean

    /** Replaces the visible stack with [route] alone. */
    public fun replaceStack(route: Route)

    /** Selects [tab]; selecting the current tab pops it to its root. */
    public fun selectTab(tab: Tab)

    /**
     * Applies a deep link. In main it shows the matched back stack in the tab whose root
     * starts it; elsewhere the link is stored and applied once main is reached. Returns
     * false when no registered pattern matches.
     */
    public fun handleDeepLink(uri: String): Boolean
}
