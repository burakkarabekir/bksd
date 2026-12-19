package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class RealtimeFaultTest {
    @Test
    fun `transport faults are retried`() {
        assertThat(RealtimeFault.NoConnection.isRetried).isTrue()
        assertThat(RealtimeFault.Timeout.isRetried).isTrue()
        assertThat(RealtimeFault.Rejected.isRetried).isTrue()
    }

    @Test
    fun `an unauthorized handshake is not retried`() {
        assertThat(RealtimeFault.Unauthorized.isRetried).isFalse()
    }

    @Test
    fun `an unmapped fault is not retried`() {
        assertThat(RealtimeFault.Unknown("boom").isRetried).isFalse()
    }

    @Test
    fun `close codes that blame the client are not retried`() {
        listOf<Short>(1002, 1003, 1007, 1008, 1009, 1010).forEach { code ->
            assertThat(RealtimeFault.Closed(code, null).isRetried, name = "code $code").isFalse()
        }
    }

    @Test
    fun `every other close code is retried`() {
        listOf<Short>(1000, 1001, 1006, 1011, 1012, 1013, 4000, 4001, 4999).forEach { code ->
            assertThat(RealtimeFault.Closed(code, "bye").isRetried, name = "code $code").isTrue()
        }
    }

    @Test
    fun `send faults are never retried by the connection`() {
        assertThat(RealtimeFault.NotConnected.isRetried).isFalse()
        assertThat(RealtimeFault.SendFailed.isRetried).isFalse()
    }
}
