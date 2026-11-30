package com.bksd.navigation

import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.collections.immutable.ImmutableList

/**
 * Creates the app's [Navigator]. Back stacks and the selected tab survive process death
 * through [registry]'s serializers; the root follows [stateStore]'s onboarding and session
 * keys; leaving a root resets its stacks; a link stored while outside main is applied on
 * reaching it; links posted to [deepLinkInbox] are applied as they arrive.
 */
@Composable
public fun rememberNavigator(
    registry: RouteRegistry,
    stateStore: StateStore,
    onboardingStart: Route,
    authStart: Route,
    tabs: ImmutableList<Tab>,
    deepLinkInbox: DeepLinkInbox? = null,
): Navigator {
    val configuration =
        remember(registry) { SavedStateConfiguration { serializersModule = registry.serializersModule } }
    val stacks =
        rememberSerializable(registry, serializer = NavStacksSerializer, configuration = configuration) {
            NavStacks.initial(onboardingStart, authStart, tabs)
        }
    val navigator =
        remember(stacks, registry, stateStore, tabs, onboardingStart, authStart) {
            stacks.reconcile(tabs)
            StateNavigator(stacks, registry, stateStore, tabs, onboardingStart, authStart)
        }
    val previousRoot = remember(navigator) { RootTracker() }
    val root = navigator.root
    LaunchedEffect(navigator, root) {
        navigator.onRootChanged(previousRoot.value, root)
        previousRoot.value = root
    }
    if (deepLinkInbox != null) {
        LaunchedEffect(navigator, deepLinkInbox) {
            deepLinkInbox.consume { uri -> navigator.handleDeepLink(uri) }
        }
    }
    return navigator
}

private class RootTracker {
    var value: AppRoot? = null
}
