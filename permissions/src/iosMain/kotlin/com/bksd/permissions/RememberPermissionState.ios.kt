package com.bksd.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
public actual fun rememberPermissionState(
    permission: Permission,
    onResult: (PermissionStatus) -> Unit,
): PermissionState {
    val scope = rememberCoroutineScope()
    val state = remember(permission) { IosPermissionState(permission, scope) }
    SideEffect { state.onResult = onResult }
    LifecycleResumeEffect(state) {
        state.refresh()
        onPauseOrDispose { }
    }
    return state
}
