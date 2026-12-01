package com.bksd.store.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.bksd.foundation.coroutines.DispatcherProvider
import okio.Path
import okio.Path.Companion.toPath

/** The default bksd store directory: `filesDir/datastore`. */
public fun defaultDataStoreDirectory(context: Context): Path = defaultDataStoreDirectory(context.filesDir.absolutePath)

internal fun defaultDataStoreDirectory(filesDir: String): Path = filesDir.toPath() / "datastore"

/**
 * Creates or returns the preferences store named [name] at the Android default
 * location `filesDir/datastore/<name>.preferences_pb`. See the common
 * [preferencesStore] for caching, dispatching and corruption behavior.
 */
public fun preferencesStore(
    context: Context,
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences> =
    preferencesStore(defaultDataStoreDirectory(context) / "$name.preferences_pb", dispatcherProvider)

internal fun defaultPreferencesPath(
    filesDir: String,
    name: String,
): Path = defaultDataStoreDirectory(filesDir) / "$name.preferences_pb"
