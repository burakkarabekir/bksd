package com.bksd.state

import androidx.appstate.statestore.StateStore

/**
 * Suspends until [appStateStore] has restored the shared keys from its DataStore (or failed
 * to, leaving defaults). Apps await this behind a splash before showing state-dependent
 * screens. Returns at once for a store not created by [appStateStore], which nothing restores.
 */
public suspend fun StateStore.awaitRestored() {
    getState(RestorationKey).value?.await()
}
