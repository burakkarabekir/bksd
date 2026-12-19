package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import platform.Foundation.NSError
import platform.Foundation.NSPOSIXErrorDomain
import platform.Foundation.NSURLErrorBadServerResponse
import platform.Foundation.NSURLErrorCannotConnectToHost
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorDNSLookupFailed
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorServerCertificateUntrusted
import platform.Foundation.NSURLErrorTimedOut
import platform.posix.ECONNRESET
import platform.posix.ENOTCONN
import platform.posix.ETIMEDOUT
import kotlin.test.Test

class IosFaultClassificationTest {
    private fun urlError(code: Long): Throwable =
        DarwinHttpRequestException(NSError.errorWithDomain(NSURLErrorDomain, code, null))

    private fun socketError(
        code: Int,
        domain: String? = NSPOSIXErrorDomain,
    ): Throwable = DarwinHttpRequestException(NSError.errorWithDomain(domain, code.toLong(), null))

    @Test
    fun `a bad server response is a rejected handshake`() {
        assertThat(urlError(NSURLErrorBadServerResponse).toRealtimeFault()).isEqualTo(RealtimeFault.Rejected)
    }

    @Test
    fun `a timed out request is a timeout`() {
        assertThat(urlError(NSURLErrorTimedOut).toRealtimeFault()).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `unreachable network and host errors are no connection`() {
        val codes =
            listOf(
                NSURLErrorNotConnectedToInternet,
                NSURLErrorNetworkConnectionLost,
                NSURLErrorCannotFindHost,
                NSURLErrorCannotConnectToHost,
                NSURLErrorDNSLookupFailed,
            )

        codes.forEach {
            assertThat(urlError(it).toRealtimeFault(), name = "code $it").isEqualTo(RealtimeFault.NoConnection)
        }
    }

    @Test
    fun `a tls failure is unknown and so not retried`() {
        val fault = urlError(NSURLErrorServerCertificateUntrusted).toRealtimeFault()

        assertThat(fault).isInstanceOf<RealtimeFault.Unknown>()
    }

    @Test
    fun `socket level errors are no connection`() {
        assertThat(socketError(ENOTCONN).toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
        assertThat(socketError(ECONNRESET).toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
        assertThat(socketError(ECONNRESET, domain = "kNWErrorDomainPOSIX").toRealtimeFault())
            .isEqualTo(RealtimeFault.NoConnection)
    }

    @Test
    fun `a socket level timeout is a timeout`() {
        assertThat(socketError(ETIMEDOUT).toRealtimeFault()).isEqualTo(RealtimeFault.Timeout)
    }

    @Test
    fun `an error from another domain is unknown`() {
        val fault = socketError(1, domain = "com.example.other").toRealtimeFault()

        assertThat(fault).isInstanceOf<RealtimeFault.Unknown>()
    }

    @Test
    fun `an engine error wrapped in a cancellation is classified by the engine error`() {
        val lostNetwork = CancellationException("cancelled", urlError(NSURLErrorNetworkConnectionLost))

        assertThat(lostNetwork.toRealtimeFault()).isEqualTo(RealtimeFault.NoConnection)
    }

    @Test
    fun `other exceptions are left to common code`() {
        assertThat(IOException("reset").platformFault()).isNull()
        assertThat(IllegalStateException("boom").platformFault()).isNull()
    }
}
