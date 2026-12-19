package com.bksd.realtime

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

internal expect fun Throwable.platformFault(): RealtimeFault?

internal fun Throwable.toRealtimeFault(): RealtimeFault {
    if (this is CancellationException) return cause?.toRealtimeFault() ?: RealtimeFault.NoConnection
    return platformFault() ?: commonFault()
}

private fun Throwable.commonFault(): RealtimeFault =
    when (this) {
        is HttpRequestTimeoutException, is ConnectTimeoutException, is SocketTimeoutException -> RealtimeFault.Timeout
        is IOException -> RealtimeFault.NoConnection
        else -> RealtimeFault.Unknown(message)
    }
