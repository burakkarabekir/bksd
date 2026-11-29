@file:OptIn(ExperimentalAtomicApi::class)

package com.bksd.store.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import okio.Path

/**
 * Creates or returns the preferences store for [path]. One instance exists per
 * resolved path: repeated calls return the cached store, and later arguments
 * are ignored for a cached path (first creation wins). The store's work runs
 * on [dispatcherProvider]'s io dispatcher. A corrupted file is replaced with
 * empty preferences, so every key falls back to its default.
 */
public fun preferencesStore(
    path: Path,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences> {
    val key = path.normalized()
    while (true) {
        val current = cache.load()
        current[key]?.let { return it.store }
        val created = createEntry(key, dispatcherProvider)
        if (cache.compareAndSet(current, current + (key to created))) return created.store
    }
}

private class StoreEntry(
    val store: DataStore<Preferences>,
    val scope: CoroutineScope,
)

private val cache = AtomicReference<Map<Path, StoreEntry>>(emptyMap())

private fun createEntry(path: Path, dispatcherProvider: DispatcherProvider): StoreEntry {
    val scope = CoroutineScope(dispatcherProvider.io + SupervisorJob())
    val store =
        PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = scope,
            produceFile = { path },
        )
    return StoreEntry(store, scope)
}

internal suspend fun closePreferencesStores() {
    val entries = cache.load()
    cache.store(emptyMap())
    entries.values.forEach { entry ->
        entry.scope.cancel()
        entry.scope.coroutineContext.job.join()
    }
}
