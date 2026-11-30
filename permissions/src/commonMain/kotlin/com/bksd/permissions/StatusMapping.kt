package com.bksd.permissions

internal fun androidStatus(
    granted: Boolean,
    requestedBefore: Boolean,
    showRationale: Boolean,
): PermissionStatus =
    if (granted) {
        PermissionStatus.Granted
    } else {
        PermissionStatus.NotGranted(canRequest = !requestedBefore || showRationale)
    }

internal enum class IosAuthorization { NotDetermined, Denied, Restricted, Authorized, Provisional, Ephemeral }

internal fun iosStatus(authorization: IosAuthorization): PermissionStatus =
    when (authorization) {
        IosAuthorization.Authorized,
        IosAuthorization.Provisional,
        IosAuthorization.Ephemeral,
        -> PermissionStatus.Granted

        IosAuthorization.NotDetermined -> PermissionStatus.NotGranted(canRequest = true)

        IosAuthorization.Denied, IosAuthorization.Restricted -> PermissionStatus.NotGranted(canRequest = false)
    }
