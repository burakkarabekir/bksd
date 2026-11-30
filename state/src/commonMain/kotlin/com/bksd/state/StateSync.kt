package com.bksd.state

import androidx.appstate.statestore.StateStore
import androidx.appstate.statestore.StateStoreKey
import androidx.compose.runtime.snapshotFlow
import androidx.datastore.core.DataStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.serialization.json.Json

internal val sharedKeys: List<SharedKey<*>> =
    listOf(SessionKey, ThemeModeKey, LocaleKey, OnboardingCompletedKey, PendingDeepLinkKey).map { SharedKey(it) }

internal object RestorationKey : StateStoreKey<CompletableDeferred<Unit>?>(defaultValue = null)

internal class SharedKey<T>(
    val storeKey: StateStoreKey<T>,
) {
    @Suppress("UNCHECKED_CAST")
    val persisted: PersistedKey<T> = storeKey as PersistedKey<T>

    fun decode(json: String): T? = runCatching { Json.decodeFromString(persisted.serializer, json) }.getOrNull()

    fun encode(value: T): String = Json.encodeToString(persisted.serializer, value)
}

internal suspend fun StateStore.syncWith(
    dataStore: DataStore<PersistedState>,
    restoration: CompletableDeferred<Unit>,
) {
    val lastWritten =
        try {
            val persisted = dataStore.data.first().values
            sharedKeys.associate { key -> key.persisted.name to restore(key, persisted) }
        } finally {
            restoration.complete(Unit)
        }
    supervisorScope {
        sharedKeys.forEach { key -> launch { writeChanges(key, lastWritten.getValue(key.persisted.name), dataStore) } }
    }
}

private fun <T> StateStore.restore(
    key: SharedKey<T>,
    persisted: Map<String, String>,
): String {
    val stored = persisted[key.persisted.name]
    if (stored != null && getState(key.storeKey).value == key.storeKey.defaultValue) {
        key.decode(stored)?.let { setState(key.storeKey, it) }
    }
    return stored ?: key.encode(key.storeKey.defaultValue)
}

private suspend fun <T> StateStore.writeChanges(
    key: SharedKey<T>,
    initiallyWritten: String,
    dataStore: DataStore<PersistedState>,
) {
    var lastWritten = initiallyWritten
    val state = getState(key.storeKey)
    snapshotFlow { state.value }.collect { value ->
        val json = key.encode(value)
        if (json != lastWritten) {
            dataStore.updateData { it.with(key.persisted.name, json) }
            lastWritten = json
        }
    }
}
