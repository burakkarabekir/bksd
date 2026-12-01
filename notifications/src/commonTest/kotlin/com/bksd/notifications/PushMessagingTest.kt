package com.bksd.notifications

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration

private class RecordingNotifier(
    private val result: Outcome<Unit, NotificationFault> = Outcome.Success(Unit),
) : Notifier {
    val shown = mutableListOf<LocalNotification>()

    override suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault> {
        shown += notification
        return result
    }

    override suspend fun schedule(
        notification: LocalNotification,
        after: Duration,
    ): Outcome<Unit, NotificationFault> = result

    override fun cancel(id: String) = Unit
}

class PushMessagingTest {
    @Test
    fun `registration starts empty`() {
        assertThat(PushMessaging(RecordingNotifier()).registration.value).isEqualTo(PushRegistration.None)
    }

    @Test
    fun `a new token replaces the registration`() {
        val push = PushMessaging(RecordingNotifier())
        push.onNewToken("first")
        push.onNewToken("second")
        assertThat(push.registration.value).isEqualTo(PushRegistration.Registered("second"))
    }

    @Test
    fun `a failure is kept until a token arrives`() {
        val push = PushMessaging(RecordingNotifier())
        push.onRegistrationFailed("no entitlement")
        assertThat(push.registration.value).isEqualTo(PushRegistration.Failed("no entitlement"))
        push.onNewToken("token")
        assertThat(push.registration.value).isEqualTo(PushRegistration.Registered("token"))
    }

    @Test
    fun `a data message with title and body is shown with its deep link`() =
        runTest {
            val notifier = RecordingNotifier()
            val data =
                mapOf(
                    "title" to "Sale",
                    "body" to "Half price",
                    "deep_link" to "bksd://product/5",
                    "id" to "sale",
                )
            assertThat(PushMessaging(notifier).onMessage(data)).isEqualTo(Outcome.Success(true))
            assertThat(
                notifier.shown,
            ).containsExactly(LocalNotification("sale", "Sale", "Half price", "bksd://product/5"))
        }

    @Test
    fun `a data message without a body shows nothing`() =
        runTest {
            val notifier = RecordingNotifier()
            assertThat(PushMessaging(notifier).onMessage(mapOf("title" to "Sale"))).isEqualTo(Outcome.Success(false))
            assertThat(notifier.shown).isEmpty()
        }

    @Test
    fun `a refused post is the notifier's fault`() =
        runTest {
            val push = PushMessaging(RecordingNotifier(Outcome.Failure(NotificationFault.NotPermitted)))
            val result = push.onMessage(mapOf("title" to "Sale", "body" to "Half price"))
            assertThat(result).isEqualTo(Outcome.Failure(NotificationFault.NotPermitted))
        }
}
