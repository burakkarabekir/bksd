package com.bksd.notifications

import com.bksd.foundation.Outcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app's side of push messaging, without a push SDK: the app forwards what its push
 * service reports and bksd keeps the registration and turns data messages into
 * notifications through [notifier], so taps open their deep link like any other
 * notification.
 *
 * Android: forward `FirebaseMessagingService.onNewToken` to [onNewToken] and the data of
 * `onMessageReceived` to [onMessage]. iOS: call `registerWithApns()` and forward the app
 * delegate's token and failure callbacks to `onApnsToken` and [onRegistrationFailed];
 * APNs alerts are shown by the system and need no [onMessage].
 *
 * All functions are safe to call from any thread.
 */
public class PushMessaging(
    private val notifier: Notifier,
) {
    private val state = MutableStateFlow<PushRegistration>(PushRegistration.None)

    /** The current registration; replays the latest value to new collectors. */
    public val registration: StateFlow<PushRegistration> = state.asStateFlow()

    /** Records a token the push service issued or rotated. */
    public fun onNewToken(token: String) {
        state.value = PushRegistration.Registered(token)
    }

    /** Records that the push service refused to register. A token that arrives later replaces it. */
    public fun onRegistrationFailed(message: String?) {
        state.value = PushRegistration.Failed(message)
    }

    /**
     * Shows the notification a data message describes (see [PushPayload]). Succeeds with
     * true when one was shown and false when [data] has no title or body; fails like
     * [Notifier.show]. Cancelling the caller cancels the post.
     */
    public suspend fun onMessage(data: Map<String, String>): Outcome<Boolean, NotificationFault> {
        val notification = pushNotification(data) ?: return Outcome.Success(false)
        return when (val shown = notifier.show(notification)) {
            is Outcome.Success -> Outcome.Success(true)
            is Outcome.Failure -> shown
        }
    }
}
