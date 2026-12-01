package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bksd.components.BarScrollState
import com.bksd.navigation.Navigator
import com.bksd.navigation.ui.TabBar

@Composable
internal fun ShellTabBar(
    navigator: Navigator,
    scrollState: BarScrollState,
    modifier: Modifier = Modifier,
) {
    TabBar(
        navigator = navigator,
        label = ::tabLabel,
        modifier = modifier,
        scrollState = scrollState,
        accessory = { PremiumAccessory(premiumActive = false, onClick = { navigator.navigate(PremiumRoute) }) },
        trailingAction = { CatalogAction(onClick = { navigator.navigate(CatalogRoute) }) },
    ) { tab, tint ->
        SampleIcon(vector = if (tab == settingsTab) settingsIcon else homeIcon, tint = tint)
    }
}
