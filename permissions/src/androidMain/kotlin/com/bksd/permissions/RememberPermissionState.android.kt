package com.bksd.permissions

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
public actual fun rememberPermissionState(
    permission: Permission,
    onResult: (PermissionStatus) -> Unit,
): PermissionState {
    val activity = requireNotNull(LocalActivity.current) { "rememberPermissionState needs an Activity in composition" }
    val state =
        remember(permission, activity) { AndroidPermissionState(permission, activity, RequestHistory(activity)) }
    val currentOnResult by rememberUpdatedState(onResult)
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            state.refresh()
            currentOnResult(state.status)
        }
    SideEffect { state.launch = launcher::launch }
    LifecycleResumeEffect(state) {
        state.refresh()
        onPauseOrDispose { }
    }
    return state
}
