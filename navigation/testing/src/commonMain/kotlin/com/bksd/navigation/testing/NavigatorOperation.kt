package com.bksd.navigation.testing

import com.bksd.navigation.Route
import com.bksd.navigation.Tab

/** One call made on a [FakeNavigator]. */
public sealed interface NavigatorOperation {
    public data class Navigate(
        public val route: Route,
    ) : NavigatorOperation

    public data object Back : NavigatorOperation

    public data class PopUpTo(
        public val route: Route,
        public val inclusive: Boolean,
    ) : NavigatorOperation

    public data class ReplaceStack(
        public val route: Route,
    ) : NavigatorOperation

    public data class SelectTab(
        public val tab: Tab,
    ) : NavigatorOperation

    public data class HandleDeepLink(
        public val uri: String,
    ) : NavigatorOperation
}
