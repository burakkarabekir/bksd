package com.bksd.sample.composeapp

import androidx.appstate.datastore.StateStorePreferences
import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.Stable
import androidx.datastore.core.DataStore
import com.bksd.navigation.DeepLinkInbox
import com.bksd.network.httpClient
import io.ktor.client.HttpClient

@Stable
class SampleDependencies(
    val productsDatabase: ProductsDatabase,
    val stateDataStore: DataStore<StateStorePreferences>,
    val stateStore: StateStore,
    val httpClient: HttpClient = httpClient(baseUrl = "https://dummyjson.com/"),
) {
    internal val deepLinkInbox = DeepLinkInbox()

    fun handleDeepLink(uri: String) {
        deepLinkInbox.post(uri)
    }
}
