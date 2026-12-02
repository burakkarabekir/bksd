package com.bksd.notifications

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import assertk.assertions.startsWith
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class NotificationActionTest {
    private val add = NotificationAction("add", "Add 250 ml")
    private val later = NotificationAction("later", "Later")

    @Test
    fun `actions survive the trip through string arrays`() {
        val actions = listOf(add, later)
        val restored = actionsFrom(actions.map { it.id }.toTypedArray(), actions.map { it.title }.toTypedArray())
        assertThat(restored).containsExactly(add, later)
    }

    @Test
    fun `missing or mismatched arrays give no actions`() {
        assertThat(actionsFrom(null, null)).isEmpty()
        assertThat(actionsFrom(arrayOf("add"), arrayOf())).isEmpty()
    }

    @Test
    fun `the category follows the actions and their titles`() {
        assertThat(actionCategoryId(listOf(add, later))).startsWith("bksd.")
        assertThat(actionCategoryId(listOf(add, later))).isEqualTo(actionCategoryId(listOf(add, later)))
        assertThat(actionCategoryId(listOf(add))).isNotEqualTo(actionCategoryId(listOf(add, later)))
        assertThat(actionCategoryId(listOf(add.copy(title = "Add 300 ml"))))
            .isNotEqualTo(actionCategoryId(listOf(add)))
    }

    @Test
    fun `a notification has no actions by default`() {
        assertThat(LocalNotification(id = "n", title = "t", body = "b").actions).isEmpty()
    }

    @Test
    fun `a tap reaches the handler and then completes`() =
        runTest {
            val received = CompletableDeferred<Pair<String, String>>()
            val done = CompletableDeferred<Unit>()
            onNotificationAction { notificationId, actionId -> received.complete(notificationId to actionId) }
            NotificationActionDispatcher.dispatch("reminder", "add") { done.complete(Unit) }
            assertThat(received.await()).isEqualTo("reminder" to "add")
            done.await()
        }

    @Test
    fun `a failing handler still completes`() =
        runTest {
            val done = CompletableDeferred<Unit>()
            onNotificationAction { _, _ -> error("boom") }
            NotificationActionDispatcher.dispatch("reminder", "add") { done.complete(Unit) }
            done.await()
        }
}
