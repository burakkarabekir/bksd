package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlin.test.Test

class FaultClassificationTest {
    @Test
    fun `a request timeout is a timeout`() {
        val fault = HttpRequestTimeoutException("wss://example.test", 1_000).toRealtimeFault()

        assertThat(fault).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `a connect timeout is a timeout`() {
        assertThat(ConnectTimeoutException("slow").toRealtimeFault()).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `a socket timeout is a timeout`() {
        assertThat(SocketTimeoutException("slow").toRealtimeFault()).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `an io failure is no connection`() {
        assertThat(IOException("reset").toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
    }

    @Test
    fun `anything else is unknown with its message`() {
        assertThat(IllegalStateException("boom").toRealtimeFault()).isEqualTo(RealtimeFault.Unknown("boom"))
    }

    @Test
    fun `a cancellation is classified by its cause`() {
        val lostNetwork = CancellationException("cancelled", IOException("network lost"))
        val unexpected = CancellationException("cancelled", IllegalStateException("boom"))

        assertThat(lostNetwork.toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
        assertThat(unexpected.toRealtimeFault()).isEqualTo(RealtimeFault.Unknown("boom"))
    }

    @Test
    fun `a cancellation without a cause is no connection`() {
        assertThat(CancellationException("closed").toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
    }
}
