package com.bksd.state

import androidx.appstate.datastore.PersistToDataStore
import androidx.appstate.datastore.StateStorePreferences
import androidx.appstate.datastore.StateStoreSerializer
import androidx.appstate.statestore.StateStore
import androidx.appstate.statestore.StateStoreKey
import androidx.compose.runtime.snapshotFlow
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okio.Buffer

private val sharedKeys: List<StateStoreKey<*>> =
    listOf(SessionKey, ThemeModeKey, LocaleKey, OnboardingCompletedKey, PendingDeepLinkKey)

/**
 * Suspends until every shared key holds the value persisted in [dataStore] — the same
 * DataStore this store syncs with. AppState restores keys asynchronously, so apps await
 * this (behind a splash) before showing state-dependent screens. Keys with nothing
 * persisted keep their defaults and are not waited on.
 */
public suspend fun StateStore.awaitRestored(dataStore: DataStore<StateStorePreferences>) {
    val persisted = persistedValues(dataStore)
    sharedKeys.forEach { key -> awaitKey(key, persisted) }
}

private suspend fun <T> StateStore.awaitKey(
    key: StateStoreKey<T>,
    persisted: Map<String, String>,
) {
    @Suppress("UNCHECKED_CAST")
    val persistence = key as PersistToDataStore<T>
    val json = persisted[persistence.name] ?: return
    val expected = Json.decodeFromString(persistence.serializer, json)
    val state = getState(key)
    snapshotFlow { state.value }.first { it == expected }
}

private suspend fun persistedValues(dataStore: DataStore<StateStorePreferences>): Map<String, String> {
    val buffer = Buffer()
    StateStoreSerializer.writeTo(dataStore.data.first(), buffer)
    val text = buffer.readUtf8()
    return if (text.isEmpty()) emptyMap() else Json.decodeFromString<Map<String, String>>(text)
}
