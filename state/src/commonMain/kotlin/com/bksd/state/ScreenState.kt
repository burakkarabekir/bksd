package com.bksd.state

import androidx.appstate.transform.transform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.savedstate.SavedStateContainer
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineScope

/**
 * Produces screen state from [produce] on [dispatcherProvider]'s default
 * dispatcher — never a hardcoded global one. Thin forwarding to AppState's
 * transform; consumers may call transform directly instead.
 */
public fun <R> screenState(
    initialValue: R,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
    container: SavedStateContainer = SavedStateContainer(),
    produce: @Composable (R) -> R,
): State<R> =
    transform(
        initialValue = initialValue,
        scope = scope,
        container = container,
        dispatcher = dispatcherProvider.default,
        onUpdate = produce,
    )
