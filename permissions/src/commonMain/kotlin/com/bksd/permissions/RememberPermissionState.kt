package com.bksd.permissions

import androidx.compose.runtime.Composable

/**
 * The [PermissionState] for [permission] in this composition. [onResult] receives the
 * status after each completed request. On Android it needs an Activity in composition.
 */
@Composable
public expect fun rememberPermissionState(
    permission: Permission,
    onResult: (PermissionStatus) -> Unit = {},
): PermissionState
