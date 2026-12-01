@file:OptIn(ExperimentalAtomicApi::class)

package com.bksd.store.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import okio.Path
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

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
): DataStore<Preferences> =
    getOrCreate(path, dispatcherProvider) { scope ->
        PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = scope,
            produceFile = { path },
        )
    }

/**
 * Creates or returns the typed store for [path], reading and writing values
 * with [serializer]. One instance exists per resolved path (shared with the
 * preference-store cache; a path belongs to exactly one store type — first
 * creation wins). Work runs on [dispatcherProvider]'s io dispatcher. A file
 * the serializer cannot read is replaced with the serializer's default value.
 */
public fun <T> dataStore(
    path: Path,
    serializer: OkioSerializer<T>,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<T> =
    getOrCreate(path, dispatcherProvider) { scope ->
        DataStoreFactory.create(
            storage = OkioStorage(systemFileSystem, serializer) { path },
            corruptionHandler = ReplaceFileCorruptionHandler { serializer.defaultValue },
            scope = scope,
        )
    }

internal expect val systemFileSystem: okio.FileSystem

private class StoreEntry(
    val store: DataStore<*>,
    val scope: CoroutineScope,
)

private val cache = AtomicReference<Map<Path, StoreEntry>>(emptyMap())

private fun <T> getOrCreate(
    path: Path,
    dispatcherProvider: DispatcherProvider,
    create: (CoroutineScope) -> DataStore<T>,
): DataStore<T> {
    val key = path.normalized()
    while (true) {
        val current = cache.load()
        current[key]?.let {
            @Suppress("UNCHECKED_CAST")
            return it.store as DataStore<T>
        }
        val scope = CoroutineScope(dispatcherProvider.io + SupervisorJob())
        val created = StoreEntry(create(scope), scope)
        if (cache.compareAndSet(current, current + (key to created))) {
            @Suppress("UNCHECKED_CAST")
            return created.store as DataStore<T>
        }
        scope.cancel()
    }
}

internal suspend fun closePreferencesStores() {
    val entries = cache.load()
    cache.store(emptyMap())
    entries.values.forEach { entry ->
        entry.scope.cancel()
        entry.scope.coroutineContext.job
            .join()
    }
}
