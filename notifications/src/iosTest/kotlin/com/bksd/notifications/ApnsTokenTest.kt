package com.bksd.notifications

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ApnsTokenTest {
    @Test
    fun `bytes become lowercase hex with leading zeros`() {
        val bytes = byteArrayOf(0x00, 0x0A, 0x7F, 0x80.toByte(), 0xFF.toByte())
        assertThat(apnsTokenString(bytes)).isEqualTo("000a7f80ff")
    }

    @Test
    fun `no bytes is an empty token`() {
        assertThat(apnsTokenString(ByteArray(0))).isEqualTo("")
    }
}
