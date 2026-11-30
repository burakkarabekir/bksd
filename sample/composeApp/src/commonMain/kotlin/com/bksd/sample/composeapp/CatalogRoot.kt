package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.bksd.design.tokens.ProvideTheme

@Composable
internal fun CatalogRoot(dependencies: SampleDependencies) {
    var themeIndex by rememberSaveable { mutableStateOf(0) }
    var darkIndex by rememberSaveable { mutableStateOf(0) }
    var pagedListOpen by rememberSaveable { mutableStateOf(false) }
    val theme = if (themeIndex == 0) sampleThemeA else sampleThemeB
    ProvideTheme(theme = theme, useDark = darkIndex == 1) {
        if (pagedListOpen) {
            ProductsRoot(dependencies = dependencies, onBack = { pagedListOpen = false })
        } else {
            CatalogScreen(
                themeIndex = themeIndex,
                onThemeSelect = { themeIndex = it },
                darkIndex = darkIndex,
                onDarkSelect = { darkIndex = it },
                onOpenPagedList = { pagedListOpen = true },
            )
        }
    }
}
