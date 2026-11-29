package com.bksd.state

import androidx.appstate.datastore.StateStorePreferences
import androidx.appstate.datastore.syncToDataStore
import androidx.appstate.statestore.StateStore
import androidx.datastore.core.DataStore
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Creates the app's StateStore and starts persisting its PersistToDataStore
 * keys to [dataStore] on [dispatcherProvider]'s io dispatcher within [scope].
 * Persistence stops when [scope] is cancelled. Reads before restoration
 * completes observe the keys' defaults.
 */
public fun appStateStore(
    dataStore: DataStore<StateStorePreferences>,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore {
    val store = StateStore()
    scope.launch(dispatcherProvider.io) {
        store.syncToDataStore(dataStore)
    }
    return store
}

internal const val STATE_STORE_FILE_NAME: String = "statestore.preferences_pb"
