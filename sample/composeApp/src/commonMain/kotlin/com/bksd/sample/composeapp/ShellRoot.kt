package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bksd.components.Screen
import com.bksd.navigation.AppRoot
import com.bksd.navigation.rememberNavigator
import com.bksd.navigation.ui.NavHost
import com.bksd.navigation.ui.TabBar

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
    val inMain = navigator.root == AppRoot.Main
    val tabBar: (@Composable () -> Unit)? =
        if (inMain) {
            { TabBar(navigator = navigator, label = ::tabLabel) }
        } else {
            null
        }
    Screen(bottomBar = tabBar) {
        NavHost(navigator = navigator, modifier = Modifier.fillMaxSize()) {
            sampleEntries(navigator, dependencies)
        }
    }
}
