package com.bksd.state

import androidx.appstate.statestore.StateStore
import androidx.datastore.core.DataStore
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Creates the app's StateStore and persists the shared keys to [dataStore] on
 * [dispatcherProvider]'s io dispatcher within [scope]: it restores them once (never
 * writing, and keeping any value already set) and then writes each change. Persistence
 * stops when [scope] is cancelled. Await [awaitRestored] before showing state-dependent UI.
 */
public fun appStateStore(
    dataStore: DataStore<PersistedState>,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore {
    ApplyNotifications.ensureStarted(dispatcherProvider.default)
    val store = StateStore()
    sharedKeys.forEach { key -> store.getState(key.storeKey) }
    val restoration = CompletableDeferred<Unit>()
    store.setState(RestorationKey, restoration)
    scope.launch(dispatcherProvider.io) {
        store.syncWith(dataStore, restoration)
    }
    return store
}

internal const val STATE_STORE_FILE_NAME: String = "statestore.preferences_pb"
