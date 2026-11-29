package com.bksd.store.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.bksd.foundation.coroutines.DispatcherProvider
import okio.Path
import okio.Path.Companion.toPath

/**
 * Creates or returns the preferences store named [name] at the Android default
 * location `filesDir/datastore/<name>.preferences_pb`. See the common
 * [preferencesStore] for caching, dispatching and corruption behavior.
 */
public fun preferencesStore(
    context: Context,
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences> = preferencesStore(defaultPreferencesPath(context.filesDir.absolutePath, name), dispatcherProvider)

internal fun defaultPreferencesPath(filesDir: String, name: String): Path = filesDir.toPath() / "datastore" / "$name.preferences_pb"
