package com.bksd.notifications

import com.bksd.foundation.Outcome
import kotlin.time.Duration

/** Posts, schedules and cancels local notifications. */
public interface Notifier {
    /** Shows [notification] now. */
    public suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault>

    /** Shows [notification] once [after] has elapsed (inexactly on Android, to avoid exact-alarm permission). */
    public suspend fun schedule(
        notification: LocalNotification,
        after: Duration,
    ): Outcome<Unit, NotificationFault>

    /** Cancels a scheduled or shown notification with [id]. */
    public fun cancel(id: String)
}
