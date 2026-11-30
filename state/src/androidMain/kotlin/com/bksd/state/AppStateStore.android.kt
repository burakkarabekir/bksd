package com.bksd.state

import android.content.Context
import androidx.appstate.datastore.StateStoreSerializer
import androidx.appstate.statestore.StateStore
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.store.prefs.dataStore
import com.bksd.store.prefs.defaultDataStoreDirectory
import kotlinx.coroutines.CoroutineScope

/**
 * [appStateStore] on the default file
 * `defaultDataStoreDirectory(context)/statestore.preferences_pb`.
 */
public fun appStateStore(
    context: Context,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore =
    appStateStore(
        dataStore =
            dataStore(
                defaultDataStoreDirectory(context) / STATE_STORE_FILE_NAME,
                StateStoreSerializer,
                dispatcherProvider,
            ),
        scope = scope,
        dispatcherProvider = dispatcherProvider,
    )
