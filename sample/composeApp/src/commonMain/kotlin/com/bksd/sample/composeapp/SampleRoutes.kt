package com.bksd.sample.composeapp

import com.bksd.navigation.Route
import com.bksd.navigation.Tab
import com.bksd.navigation.routeRegistry
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute : Route

@Serializable
data object LoginRoute : Route

@Serializable
data object ProductsRoute : Route

@Serializable
data class ProductDetailRoute(
    val id: Int,
) : Route {
    override val requiresAuth: Boolean get() = true
}

@Serializable
data object SettingsRoute : Route

@Serializable
data object CatalogRoute : Route

@Serializable
data object LogoutRoute : Route

@Serializable
data object AboutRoute : Route

@Serializable
data object PremiumRoute : Route

@Serializable
data object DiagnosticsRoute : Route

@Serializable
data object RealtimeRoute : Route

internal const val PRODUCT_DEEP_LINK = "bksd://product/{id}"

internal val homeTab = Tab(id = "home", root = ProductsRoute)
internal val settingsTab = Tab(id = "settings", root = SettingsRoute)
internal val sampleTabs = persistentListOf(homeTab, settingsTab)

internal val sampleRoutes =
    routeRegistry {
        route<OnboardingRoute>()
        route<LoginRoute>()
        route<ProductsRoute>()
        route<ProductDetailRoute>(PRODUCT_DEEP_LINK) { listOf(ProductsRoute, it) }
        route<SettingsRoute>()
        route<CatalogRoute>()
        route<LogoutRoute>()
        route<AboutRoute>()
        route<PremiumRoute>()
        route<DiagnosticsRoute>()
        route<RealtimeRoute>()
    }

internal fun tabLabel(tab: Tab): String = if (tab == settingsTab) "Settings" else "Home"

internal fun productSharedKey(id: Int): String = "product-$id"
