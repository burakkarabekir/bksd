package com.bksd.sample.composeapp

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.scene.DialogSceneStrategy
import com.bksd.navigation.Navigator
import com.bksd.navigation.Route
import com.bksd.navigation.ui.SheetSceneStrategy
import com.bksd.state.OnboardingCompletedKey
import com.bksd.state.Session
import com.bksd.state.SessionKey

internal fun EntryProviderScope<Route>.sampleEntries(
    navigator: Navigator,
    dependencies: SampleDependencies,
) {
    val stateStore = dependencies.stateStore
    entry<OnboardingRoute> {
        OnboardingRoot(onDone = { stateStore[OnboardingCompletedKey] = true })
    }
    entry<LoginRoute> {
        LoginRoot(onLogIn = { name -> stateStore[SessionKey] = Session.LoggedIn(userId = name) })
    }
    entry<ProductsRoute> {
        ProductsRoot(dependencies = dependencies, onOpenProduct = { id -> navigator.navigate(ProductDetailRoute(id)) })
    }
    entry<ProductDetailRoute> { route ->
        ProductDetailRoot(id = route.id, dependencies = dependencies, onBack = { navigator.back() })
    }
    entry<SettingsRoute> {
        SettingsRoot(
            dependencies = dependencies,
            onOpenCatalog = { navigator.navigate(CatalogRoute) },
            onOpenAbout = { navigator.navigate(AboutRoute) },
            onLogOut = { navigator.navigate(LogoutRoute) },
            onOpenPremium = { navigator.navigate(PremiumRoute) },
            onOpenDiagnostics = { navigator.navigate(DiagnosticsRoute) },
            onOpenRealtime = { navigator.navigate(RealtimeRoute) },
        )
    }
    entry<PremiumRoute> { PremiumRoot(dependencies = dependencies, onBack = { navigator.back() }) }
    entry<DiagnosticsRoute> { DiagnosticsRoot(dependencies = dependencies, onBack = { navigator.back() }) }
    entry<RealtimeRoute> { RealtimeRoot(dependencies = dependencies, onBack = { navigator.back() }) }
    entry<CatalogRoute> { CatalogRoot(onBack = { navigator.back() }) }
    entry<LogoutRoute>(metadata = DialogSceneStrategy.dialog()) {
        LogoutDialog(
            onConfirm = { stateStore[SessionKey] = Session.LoggedOut },
            onDismiss = { navigator.back() },
        )
    }
    entry<AboutRoute>(metadata = SheetSceneStrategy.sheet()) { AboutSheet(onClose = { navigator.back() }) }
}
