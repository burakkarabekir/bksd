package com.bksd.state

import android.content.Context
import androidx.appstate.datastore.StateStorePreferences
import androidx.appstate.datastore.StateStoreSerializer
import androidx.appstate.statestore.StateStore
import androidx.datastore.core.DataStore
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.store.prefs.dataStore
import com.bksd.store.prefs.defaultDataStoreDirectory
import kotlinx.coroutines.CoroutineScope

/** The app's state DataStore at `defaultDataStoreDirectory(context)/statestore.preferences_pb`. */
public fun appStateDataStore(
    context: Context,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<StateStorePreferences> =
    dataStore(defaultDataStoreDirectory(context) / STATE_STORE_FILE_NAME, StateStoreSerializer, dispatcherProvider)

/** [appStateStore] on [appStateDataStore]. */
public fun appStateStore(
    context: Context,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore =
    appStateStore(
        dataStore = appStateDataStore(context, dispatcherProvider),
        scope = scope,
        dispatcherProvider = dispatcherProvider,
    )
