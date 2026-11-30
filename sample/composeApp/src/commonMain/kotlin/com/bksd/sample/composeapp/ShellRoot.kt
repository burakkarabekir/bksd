package com.bksd.sample.composeapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bksd.design.tokens.Tokens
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
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Tokens.colors.background)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
    ) {
        NavHost(
            navigator = navigator,
            modifier = Modifier.weight(1f).then(if (inMain) Modifier else Modifier.navigationBarsPadding()),
        ) {
            sampleEntries(navigator, dependencies)
        }
        if (inMain) TabBar(navigator = navigator, label = ::tabLabel)
    }
}
