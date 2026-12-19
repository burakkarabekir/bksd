package com.bksd.sample.composeapp

internal sealed interface RealtimeAction {
    data class UrlChange(
        val url: String,
    ) : RealtimeAction

    data class GateChange(
        val open: Boolean,
    ) : RealtimeAction

    data class DraftChange(
        val draft: String,
    ) : RealtimeAction

    data object SendText : RealtimeAction

    data object SendBytes : RealtimeAction

    data object RetryNow : RealtimeAction
}
