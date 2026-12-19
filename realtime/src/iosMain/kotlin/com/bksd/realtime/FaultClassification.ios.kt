package com.bksd.realtime

import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSError
import platform.Foundation.NSPOSIXErrorDomain
import platform.Foundation.NSURLErrorBadServerResponse
import platform.Foundation.NSURLErrorCannotConnectToHost
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorDNSLookupFailed
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorTimedOut
import platform.posix.ETIMEDOUT

private const val NETWORK_POSIX_ERROR_DOMAIN = "kNWErrorDomainPOSIX"

internal actual fun Throwable.platformFault(): RealtimeFault? =
    (this as? DarwinHttpRequestException)?.origin?.toRealtimeFault()

internal fun NSError.toRealtimeFault(): RealtimeFault =
    when (domain) {
        NSURLErrorDomain -> urlLoadingFault()
        NSPOSIXErrorDomain, NETWORK_POSIX_ERROR_DOMAIN -> socketFault()
        else -> RealtimeFault.Unknown(localizedDescription)
    }

private fun NSError.urlLoadingFault(): RealtimeFault =
    when (code) {
        NSURLErrorBadServerResponse -> RealtimeFault.Rejected

        NSURLErrorTimedOut -> RealtimeFault.Timeout

        NSURLErrorNotConnectedToInternet,
        NSURLErrorNetworkConnectionLost,
        NSURLErrorCannotFindHost,
        NSURLErrorCannotConnectToHost,
        NSURLErrorDNSLookupFailed,
        -> RealtimeFault.NoConnection

        else -> RealtimeFault.Unknown(localizedDescription)
    }

private fun NSError.socketFault(): RealtimeFault =
    if (code == ETIMEDOUT.toLong()) RealtimeFault.Timeout else RealtimeFault.NoConnection
