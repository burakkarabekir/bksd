package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import com.bksd.components.OnboardingPage
import com.bksd.components.OnboardingScreen
import kotlinx.collections.immutable.persistentListOf

private val onboardingPages =
    persistentListOf(
        OnboardingPage(title = "Welcome to bksd", description = "A sample built only from bksd SDK modules."),
        OnboardingPage(title = "Works offline", description = "Products are cached on the device as you browse."),
        OnboardingPage(title = "Your theme", description = "Pick light, dark or automatic in Settings."),
    )

@Composable
internal fun OnboardingRoot(onDone: () -> Unit) {
    OnboardingScreen(pages = onboardingPages, onDone = onDone)
}
