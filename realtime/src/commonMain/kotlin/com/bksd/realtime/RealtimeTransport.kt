package com.bksd.realtime

import com.bksd.foundation.Outcome
import kotlinx.coroutines.channels.ReceiveChannel

internal fun interface RealtimeTransport {
    suspend fun open(
        url: String,
        headers: Map<String, String>,
    ): Outcome<RealtimeSession, RealtimeFault>
}

internal interface RealtimeSession {
    val frames: ReceiveChannel<RealtimeFrame>

    suspend fun send(frame: RealtimeFrame): Boolean

    suspend fun awaitEnd(): RealtimeFault

    suspend fun close()
}
