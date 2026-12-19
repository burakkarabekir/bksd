package com.bksd.sample.composeapp

import com.bksd.realtime.ConnectionState
import com.bksd.realtime.RealtimeFault
import com.bksd.realtime.RealtimeFrame

private const val SHOWN_TEXT_LENGTH = 80

internal fun ConnectionState.label(): String =
    when (this) {
        ConnectionState.Idle -> "Idle: the gate is closed"
        is ConnectionState.Connecting -> "Connecting, attempt $attempt"
        ConnectionState.Connected -> "Connected"
        is ConnectionState.Waiting -> "Waiting ${retryIn.inWholeSeconds} s after: ${cause.label()}"
        is ConnectionState.Failed -> "Failed, not retried: ${fault.label()}"
    }

internal fun RealtimeFault.label(): String =
    when (this) {
        RealtimeFault.NotConnected -> "not connected"
        RealtimeFault.SendFailed -> "the connection dropped while sending"
        RealtimeFault.Unauthorized -> "the server answered 401"
        RealtimeFault.Rejected -> "the server refused the handshake"
        RealtimeFault.NoConnection -> "no connection"
        RealtimeFault.Timeout -> "timed out"
        is RealtimeFault.Closed -> "closed by the server with code $code"
        is RealtimeFault.Unknown -> "error (${message ?: "unknown"})"
    }

internal fun RealtimeFrame.label(): String =
    when (this) {
        is RealtimeFrame.Text -> text.take(SHOWN_TEXT_LENGTH)
        is RealtimeFrame.Binary -> "${bytes.size} bytes"
    }
