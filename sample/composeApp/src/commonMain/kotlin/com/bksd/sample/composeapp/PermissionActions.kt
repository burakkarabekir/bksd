package com.bksd.sample.composeapp

import com.bksd.permissions.PermissionState
import com.bksd.permissions.PermissionStatus

internal fun PermissionState.requestOrOpenSettings() {
    when (val current = status) {
        PermissionStatus.Granted -> Unit
        is PermissionStatus.NotGranted -> if (current.canRequest) request() else openSettings()
    }
}
