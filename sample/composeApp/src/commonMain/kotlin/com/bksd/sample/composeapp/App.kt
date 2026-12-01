package com.bksd.sample.composeapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.bksd.components.SplashScreen
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.systemReduceMotion
import com.bksd.state.ThemeMode
import com.bksd.state.ThemeModeKey
import com.bksd.state.awaitRestored

@Composable
fun App(dependencies: SampleDependencies) {
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(dependencies) {
        dependencies.stateStore.awaitRestored()
        restored = true
    }
    val themeMode by dependencies.stateStore.getState(ThemeModeKey)
    ProvideTheme(
        theme = sampleThemeA,
        useDark = useDark(themeMode, isSystemInDarkTheme()),
        reduceMotion = systemReduceMotion(),
    ) {
        if (restored) ShellRoot(dependencies) else SplashScreen(title = "bksd")
    }
}

private fun useDark(
    mode: ThemeMode,
    systemDark: Boolean,
): Boolean =
    when (mode) {
        ThemeMode.Auto -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
