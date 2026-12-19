package com.bksd.realtime

import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readBytes
import io.ktor.websocket.readText
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

private val closeReasonWait = 2.seconds
private val closeTimeout = 2.seconds
private const val CLOSED_WITHOUT_CLOSE_FRAME: Short = 1006

internal class KtorRealtimeSession(
    private val socket: DefaultClientWebSocketSession,
) : RealtimeSession {
    private val received = Channel<RealtimeFrame>()
    private val end = CompletableDeferred<RealtimeFault>()

    override val frames: ReceiveChannel<RealtimeFrame> get() = received

    suspend fun run() {
        try {
            end.complete(forwardUntilEnd())
        } finally {
            end.complete(RealtimeFault.NoConnection)
            received.close()
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun send(frame: RealtimeFrame): Boolean =
        try {
            socket.send(frame.toKtorFrame())
            true
        } catch (cause: Throwable) {
            currentCoroutineContext().ensureActive()
            false
        }

    override suspend fun awaitEnd(): RealtimeFault = end.await()

    override suspend fun close() {
        withContext(NonCancellable) {
            withTimeoutOrNull(closeTimeout) {
                socket.close()
                socket.closeReason.join()
            }
            received.cancel()
            socket.cancel()
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun forwardUntilEnd(): RealtimeFault =
        try {
            for (frame in socket.incoming) frame.toRealtimeFrame()?.let { received.send(it) }
            closeFault()
        } catch (cause: Throwable) {
            currentCoroutineContext().ensureActive()
            cause.toRealtimeFault()
        }

    private suspend fun closeFault(): RealtimeFault {
        val reason = withTimeoutOrNull(closeReasonWait) { socket.closeReason.await() }
        if (reason == null || reason.code == CLOSED_WITHOUT_CLOSE_FRAME) return RealtimeFault.NoConnection
        return RealtimeFault.Closed(reason.code, reason.message.ifEmpty { null })
    }
}

private fun Frame.toRealtimeFrame(): RealtimeFrame? =
    when (this) {
        is Frame.Text -> RealtimeFrame.Text(readText())
        is Frame.Binary -> RealtimeFrame.Binary(ByteString(readBytes()))
        else -> null
    }

private fun RealtimeFrame.toKtorFrame(): Frame =
    when (this) {
        is RealtimeFrame.Text -> Frame.Text(text)
        is RealtimeFrame.Binary -> Frame.Binary(true, bytes.toByteArray())
    }
