package com.bksd.sample.composeapp

import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.Stable
import com.bksd.haptics.Haptics
import com.bksd.monetization.Entitlements
import com.bksd.monetization.Store
import com.bksd.navigation.DeepLinkInbox
import com.bksd.network.httpClient
import com.bksd.notifications.Notifier
import com.bksd.notifications.PushMessaging
import com.bksd.notifications.onNotificationAction
import com.bksd.store.secure.SecureStorage
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow

@Stable
class SampleDependencies(
    val productsDatabase: ProductsDatabase,
    val stateStore: StateStore,
    val notifier: Notifier,
    val platformStore: Store,
    val secureStorage: SecureStorage,
    val haptics: Haptics,
    val httpClient: HttpClient = httpClient(baseUrl = "https://dummyjson.com/"),
) {
    internal val deepLinkInbox = DeepLinkInbox()

    val push = PushMessaging(notifier)

    val lastNotificationAction = MutableStateFlow("None tapped yet")

    init {
        onNotificationAction { notificationId, actionId ->
            lastNotificationAction.value = "$actionId on $notificationId"
        }
    }

    internal val entitlements = Entitlements(demoStore, grants = mapOf(PREMIUM_PRODUCT_ID to PREMIUM_ENTITLEMENT))

    fun handleDeepLink(uri: String) {
        deepLinkInbox.post(uri)
    }
}
