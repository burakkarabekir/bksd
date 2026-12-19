package com.bksd.realtime

import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.foundation.logging.Logger
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow

/**
 * Creates a connection to [url] (`ws://` or `wss://`) on [httpClient] that lives in [scope]:
 * cancelling the scope closes the socket, ends in [ConnectionState.Idle] and never reconnects.
 * [httpClient] is not closed by the connection and needs no WebSockets plugin installed; a
 * retry plugin on it does not apply to the handshake, which only [backoff] retries.
 *
 * The connection is wanted while the latest value of [gate] is `true`; before the first value
 * the gate counts as closed, and a gate that completes keeps its last value. When the gate
 * closes, the socket closes and the state is [ConnectionState.Idle]; when it reopens, an attempt
 * starts at once with the attempt count back at 1.
 *
 * [headers] is called before every attempt, so a refreshed token is used on the next connect.
 * An exception from [gate] or [headers] is not caught: it fails [scope]. An app without
 * credentials closes its gate instead.
 *
 * At most [incomingCapacity] frames, at least 1, wait for a slow collector of
 * [RealtimeConnection.incoming]; beyond that [onIncomingOverflow] applies. Throws
 * [IllegalArgumentException] when [incomingCapacity] is below 1.
 *
 * The connection sends no pings of its own. To have a silently dead socket noticed, turn on the
 * engine's pings on [httpClient]: OkHttp's `pingInterval` on Android, the WebSockets plugin's on
 * iOS.
 *
 * State changes and fault kinds go to [logger]; frame contents and header values are never logged.
 */
@Suppress("LongParameterList")
public fun realtimeConnection(
    httpClient: HttpClient,
    url: String,
    gate: Flow<Boolean>,
    scope: CoroutineScope,
    headers: suspend () -> Map<String, String> = { emptyMap() },
    backoff: BackoffPolicy = exponentialBackoff(),
    incomingCapacity: Int = 100,
    onIncomingOverflow: BufferOverflow = BufferOverflow.SUSPEND,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
    logger: Logger? = null,
): RealtimeConnection {
    requireCapacity(incomingCapacity)
    val transport = KtorRealtimeTransport(httpClient)
    scope.coroutineContext[Job]?.invokeOnCompletion { transport.close() }
    return realtimeConnection(
        transport = transport,
        url = url,
        gate = gate,
        scope = scope,
        headers = headers,
        backoff = backoff,
        incomingCapacity = incomingCapacity,
        onIncomingOverflow = onIncomingOverflow,
        dispatcherProvider = dispatcherProvider,
        logger = logger,
    )
}

@Suppress("LongParameterList")
internal fun realtimeConnection(
    transport: RealtimeTransport,
    url: String,
    gate: Flow<Boolean>,
    scope: CoroutineScope,
    headers: suspend () -> Map<String, String> = { emptyMap() },
    backoff: BackoffPolicy = exponentialBackoff(),
    incomingCapacity: Int = 100,
    onIncomingOverflow: BufferOverflow = BufferOverflow.SUSPEND,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
    logger: Logger? = null,
): RealtimeConnection {
    requireCapacity(incomingCapacity)
    val connection =
        DefaultRealtimeConnection(
            transport = transport,
            url = url,
            headers = headers,
            backoff = backoff,
            logger = logger,
            incomingCapacity = incomingCapacity,
            onIncomingOverflow = onIncomingOverflow,
        )
    connection.start(scope, gate, dispatcherProvider.default)
    return connection
}

private fun requireCapacity(incomingCapacity: Int) {
    require(incomingCapacity >= 1) { "incomingCapacity must be at least 1, was $incomingCapacity" }
}
