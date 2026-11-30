package com.bksd.sample.composeapp

import com.bksd.permissions.PermissionStatus

internal fun permissionLabel(status: PermissionStatus): String =
    when (status) {
        PermissionStatus.Granted -> "Allowed"
        is PermissionStatus.NotGranted -> if (status.canRequest) "Tap to allow" else "Blocked — tap to open settings"
    }
