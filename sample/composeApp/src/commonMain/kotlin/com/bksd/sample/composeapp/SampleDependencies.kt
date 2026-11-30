package com.bksd.sample.composeapp

import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.Stable
import com.bksd.navigation.DeepLinkInbox
import com.bksd.network.httpClient
import com.bksd.notifications.Notifier
import io.ktor.client.HttpClient

@Stable
class SampleDependencies(
    val productsDatabase: ProductsDatabase,
    val stateStore: StateStore,
    val notifier: Notifier,
    val httpClient: HttpClient = httpClient(baseUrl = "https://dummyjson.com/"),
) {
    internal val deepLinkInbox = DeepLinkInbox()

    fun handleDeepLink(uri: String) {
        deepLinkInbox.post(uri)
    }
}
