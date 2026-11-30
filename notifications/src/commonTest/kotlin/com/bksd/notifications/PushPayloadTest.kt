package com.bksd.notifications

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.startsWith
import kotlin.test.Test

class PushPayloadTest {
    @Test
    fun `full payload converts`() {
        val notification =
            pushNotification(
                mapOf(
                    PushPayload.ID to "promo-1",
                    PushPayload.TITLE to "Sale",
                    PushPayload.BODY to "Lipstick is half price",
                    PushPayload.DEEP_LINK to "bksd://product/4",
                ),
            )
        assertThat(notification).isEqualTo(
            LocalNotification(
                id = "promo-1",
                title = "Sale",
                body = "Lipstick is half price",
                deepLink = "bksd://product/4",
            ),
        )
    }

    @Test
    fun `missing title or body is rejected`() {
        assertThat(pushNotification(mapOf(PushPayload.BODY to "No title"))).isNull()
        assertThat(pushNotification(mapOf(PushPayload.TITLE to "No body"))).isNull()
        assertThat(pushNotification(mapOf(PushPayload.TITLE to " ", PushPayload.BODY to "Blank title"))).isNull()
    }

    @Test
    fun `derived id is stable and link is optional`() {
        val data = mapOf(PushPayload.TITLE to "Hello", PushPayload.BODY to "World")
        val first = pushNotification(data)
        assertThat(first).isNotNull()
        assertThat(first!!.id).startsWith("push:")
        assertThat(pushNotification(data)!!.id).isEqualTo(first.id)
        assertThat(first.deepLink).isNull()
    }
}
