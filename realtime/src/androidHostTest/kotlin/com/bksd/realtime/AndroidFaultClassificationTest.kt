package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import java.io.EOFException
import java.net.ConnectException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException
import kotlin.test.Test

class AndroidFaultClassificationTest {
    @Test
    fun `a protocol exception is a rejected handshake`() {
        val fault = ProtocolException("Expected HTTP 101 response but was '403 Forbidden'").toRealtimeFault()

        assertThat(fault).isEqualTo(RealtimeFault.Rejected)
    }

    @Test
    fun `a socket timeout is a timeout`() {
        assertThat(SocketTimeoutException("timeout").toRealtimeFault()).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `a tls failure is unknown and so not retried`() {
        assertThat(
            SSLException("bad certificate").toRealtimeFault(),
        ).isEqualTo(RealtimeFault.Unknown("bad certificate"))
        assertThat(SSLHandshakeException("no trust").toRealtimeFault()).isEqualTo(RealtimeFault.Unknown("no trust"))
    }

    @Test
    fun `other io failures are left to common code and become no connection`() {
        val failures =
            listOf(UnknownHostException("host"), ConnectException("refused"), SocketException("reset"), EOFException())

        failures.forEach {
            assertThat(it.platformFault(), name = "$it").isNull()
            assertThat(it.toRealtimeFault(), name = "$it").isEqualTo(RealtimeFault.NoConnection)
        }
    }
}
