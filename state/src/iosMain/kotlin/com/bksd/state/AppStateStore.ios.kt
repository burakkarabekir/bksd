package com.bksd.state

import androidx.appstate.datastore.StateStoreSerializer
import androidx.appstate.statestore.StateStore
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.store.prefs.dataStore
import com.bksd.store.prefs.defaultDataStoreDirectory
import kotlinx.coroutines.CoroutineScope

/**
 * [appStateStore] on the default file
 * `defaultDataStoreDirectory()/statestore.preferences_pb`.
 */
public fun appStateStore(
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore =
    appStateStore(
        dataStore =
            dataStore(
                defaultDataStoreDirectory() / STATE_STORE_FILE_NAME,
                StateStoreSerializer,
                dispatcherProvider,
            ),
        scope = scope,
        dispatcherProvider = dispatcherProvider,
    )
