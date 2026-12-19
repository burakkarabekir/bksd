package com.bksd.realtime

import com.bksd.foundation.Outcome
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.retry
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.request.header
import io.ktor.client.request.prepareRequest
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.takeFrom
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

private typealias Opening = CompletableDeferred<Outcome<RealtimeSession, RealtimeFault>>

internal class KtorRealtimeTransport(
    httpClient: HttpClient,
) : RealtimeTransport {
    private val client = httpClient.config { install(WebSockets) }

    fun close() {
        client.close()
    }

    override suspend fun open(
        url: String,
        headers: Map<String, String>,
    ): Outcome<RealtimeSession, RealtimeFault> {
        val opening: Opening = CompletableDeferred()
        val call = client.launch { call(url, headers, opening) }
        call.invokeOnCompletion { opening.complete(Outcome.Failure(RealtimeFault.NoConnection)) }
        return try {
            opening.await()
        } catch (cancellation: CancellationException) {
            call.cancel()
            throw cancellation
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun call(
        url: String,
        headers: Map<String, String>,
        opening: Opening,
    ) {
        try {
            client
                .prepareRequest {
                    this.url.takeFrom(url)
                    headers.forEach { (name, value) -> header(name, value) }
                    retry { noRetry() }
                }.execute { response -> hold(response, opening) }
        } catch (cause: Throwable) {
            currentCoroutineContext().ensureActive()
            opening.complete(Outcome.Failure(cause.toRealtimeFault()))
        }
    }

    private suspend fun hold(
        response: HttpResponse,
        opening: Opening,
    ) {
        when (response.status) {
            HttpStatusCode.SwitchingProtocols -> {
                val session = KtorRealtimeSession(response.body())
                opening.complete(Outcome.Success(session))
                session.run()
            }

            HttpStatusCode.Unauthorized -> {
                opening.complete(Outcome.Failure(RealtimeFault.Unauthorized))
            }

            else -> {
                opening.complete(Outcome.Failure(RealtimeFault.Rejected))
            }
        }
    }
}
