package com.bksd.permissions.testing

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bksd.permissions.Permission
import com.bksd.permissions.PermissionState
import com.bksd.permissions.PermissionStatus

/**
 * A [PermissionState] for tests and previews: [status] is settable, and [requestCount] and
 * [settingsOpenCount] record the actions. [resultOfRequest], when set, becomes the status
 * after each request.
 */
@Stable
public class FakePermissionState(
    override val permission: Permission,
    status: PermissionStatus = PermissionStatus.NotGranted(canRequest = true),
    public var resultOfRequest: PermissionStatus? = null,
) : PermissionState {
    override var status: PermissionStatus by mutableStateOf(status)

    public var requestCount: Int by mutableIntStateOf(0)
        private set

    public var settingsOpenCount: Int by mutableIntStateOf(0)
        private set

    override fun request() {
        requestCount++
        resultOfRequest?.let { status = it }
    }

    override fun openSettings() {
        settingsOpenCount++
    }
}
