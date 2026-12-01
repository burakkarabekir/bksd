package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bksd.components.Screen
import com.bksd.components.barScroll
import com.bksd.components.rememberBarScrollState
import com.bksd.navigation.AppRoot
import com.bksd.navigation.rememberNavigator
import com.bksd.navigation.ui.NavHost

@Composable
internal fun ShellRoot(dependencies: SampleDependencies) {
    val navigator =
        rememberNavigator(
            registry = sampleRoutes,
            stateStore = dependencies.stateStore,
            onboardingStart = OnboardingRoute,
            authStart = LoginRoute,
            tabs = sampleTabs,
            deepLinkInbox = dependencies.deepLinkInbox,
        )
    val showTabBar = navigator.root == AppRoot.Main && navigator.backStack.lastOrNull() != CatalogRoute
    val barScroll = rememberBarScrollState()
    val tabBar: (@Composable () -> Unit)? =
        if (showTabBar) {
            { ShellTabBar(navigator = navigator, scrollState = barScroll) }
        } else {
            null
        }
    Screen(modifier = Modifier.barScroll(barScroll), bottomBar = tabBar) {
        NavHost(navigator = navigator, modifier = Modifier.fillMaxSize()) {
            sampleEntries(navigator, dependencies)
        }
    }
}
