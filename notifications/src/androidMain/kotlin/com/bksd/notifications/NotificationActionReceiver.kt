package com.bksd.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

internal class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val notificationId = intent.getStringExtra(EXTRA_NOTIFICATION_ID) ?: return
        val actionId = intent.getStringExtra(EXTRA_ACTION_ID) ?: return
        val pending = goAsync()
        val manager = context.getSystemService(NotificationManager::class.java)
        NotificationActionDispatcher.dispatch(notificationId, actionId) {
            manager.cancel(notificationId.hashCode())
            pending.finish()
        }
    }

    companion object {
        const val EXTRA_NOTIFICATION_ID = "com.bksd.notifications.ACTION_NOTIFICATION_ID"
        const val EXTRA_ACTION_ID = "com.bksd.notifications.ACTION_ID"
    }
}
