package com.bksd.permissions

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal val Permission.manifestName: String?
    get() =
        when (this) {
            Permission.Camera -> {
                Manifest.permission.CAMERA
            }

            Permission.Notifications -> {
                if (Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.TIRAMISU
                ) {
                    Manifest.permission.POST_NOTIFICATIONS
                } else {
                    null
                }
            }
        }

@Stable
internal class AndroidPermissionState(
    override val permission: Permission,
    private val activity: Activity,
    private val history: RequestHistory,
) : PermissionState {
    var launch: (String) -> Unit = {}

    override var status: PermissionStatus by mutableStateOf(readStatus())
        private set

    fun refresh() {
        status = readStatus()
    }

    override fun request() {
        val name = permission.manifestName ?: return
        val current = status
        if (current !is PermissionStatus.NotGranted || !current.canRequest) return
        history.markRequested(name)
        launch(name)
    }

    override fun openSettings() {
        val intent =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.startActivity(intent)
    }

    private fun readStatus(): PermissionStatus {
        val name =
            permission.manifestName
                ?: return if (notificationsEnabled()) {
                    PermissionStatus.Granted
                } else {
                    PermissionStatus.NotGranted(
                        canRequest = false,
                    )
                }
        return androidStatus(
            granted = activity.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED,
            requestedBefore = history.wasRequested(name),
            showRationale = activity.shouldShowRequestPermissionRationale(name),
        )
    }

    private fun notificationsEnabled(): Boolean =
        activity.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
}
