package com.bksd.realtime

import java.net.ProtocolException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

internal actual fun Throwable.platformFault(): RealtimeFault? =
    when (this) {
        is ProtocolException -> RealtimeFault.Rejected
        is SocketTimeoutException -> RealtimeFault.Timeout
        is SSLException -> RealtimeFault.Unknown(message)
        else -> null
    }
