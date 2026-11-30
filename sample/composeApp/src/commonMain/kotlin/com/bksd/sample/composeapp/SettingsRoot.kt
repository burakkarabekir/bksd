package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.bksd.state.Session
import com.bksd.state.SessionKey
import com.bksd.state.ThemeModeKey

@Composable
internal fun SettingsRoot(
    dependencies: SampleDependencies,
    onOpenCatalog: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogOut: () -> Unit,
) {
    val stateStore = dependencies.stateStore
    val themeMode by stateStore.getState(ThemeModeKey)
    val session by stateStore.getState(SessionKey)
    SettingsScreen(
        userName = (session as? Session.LoggedIn)?.userId.orEmpty(),
        themeMode = themeMode,
        onThemeModeChange = { stateStore.setState(ThemeModeKey, it) },
        onOpenCatalog = onOpenCatalog,
        onOpenAbout = onOpenAbout,
        onLogOut = onLogOut,
    )
}
