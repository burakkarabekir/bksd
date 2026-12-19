package com.bksd.sample.composeapp

internal sealed interface RealtimeAction {
    data class GateChange(
        val open: Boolean,
    ) : RealtimeAction

    data object SendText : RealtimeAction

    data object SendBytes : RealtimeAction

    data object RetryNow : RealtimeAction
}
