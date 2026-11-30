package com.bksd.navigation

import kotlinx.serialization.Serializable

@Serializable
internal data object Welcome : Route

@Serializable
internal data object Login : Route

@Serializable
internal data object Home : Route

@Serializable
internal data object Settings : Route

@Serializable
internal data object Featured : Route

@Serializable
internal data class Detail(
    val id: Int,
) : Route

@Serializable
internal data object Account : Route {
    override val requiresAuth: Boolean get() = true
}

internal val homeTab = Tab(id = "home", root = Home)
internal val settingsTab = Tab(id = "settings", root = Settings)
internal val testTabs = listOf(homeTab, settingsTab)
