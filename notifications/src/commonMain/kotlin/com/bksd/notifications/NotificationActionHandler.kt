package com.bksd.notifications

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile

/**
 * Receives taps on notification action buttons. It runs in the background, possibly in a process
 * started only for the tap, and the system allows it a few seconds: keep it short.
 */
public fun interface NotificationActionHandler {
    public suspend fun onAction(
        notificationId: String,
        actionId: String,
    )
}

/**
 * Sets the app's action handler. Call it at process start (Android: `Application.onCreate`;
 * iOS: at launch, together with `installNotificationHandling`), so actions work when the app was
 * not running.
 */
public fun onNotificationAction(handler: NotificationActionHandler) {
    NotificationActionDispatcher.handler = handler
}

internal object NotificationActionDispatcher {
    @Volatile
    var handler: NotificationActionHandler? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Suppress("TooGenericExceptionCaught")
    fun dispatch(
        notificationId: String,
        actionId: String,
        onDone: () -> Unit,
    ) {
        scope.launch {
            try {
                handler?.onAction(notificationId, actionId)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
            } finally {
                onDone()
            }
        }
    }
}

internal fun actionCategoryId(actions: List<NotificationAction>): String =
    "bksd." +
        actions
            .joinToString("|") { "${it.id}=${it.title}" }
            .hashCode()
            .toUInt()
            .toString(radix = 16)

internal fun actionsFrom(
    ids: Array<String>?,
    titles: Array<String>?,
): List<NotificationAction> {
    if (ids == null || titles == null || ids.size != titles.size) return emptyList()
    return ids.indices.map { index -> NotificationAction(ids[index], titles[index]) }
}
