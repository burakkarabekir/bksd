package com.bksd.network

import com.bksd.foundation.logging.Logger
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import io.ktor.client.plugins.logging.LogLevel as KtorLogLevel
import io.ktor.client.plugins.logging.Logger as KtorLogger

private const val CONNECT_TIMEOUT_MILLIS = 10_000L
private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val MAX_RETRIES = 2

/**
 * Creates a configured [HttpClient]: JSON negotiation (ignoring unknown keys),
 * bearer auth with one refresh-and-replay when [tokenProvider] is set, retries
 * (max 2, exponential backoff, GET/HEAD, connection/timeout/502-504), connect
 * timeout 10s / request timeout 30s, and redacted wire logging at INFO when
 * [logger] is set. [configure] applies on top of the defaults.
 */
public fun httpClient(
    baseUrl: String,
    tokenProvider: AuthTokenProvider? = null,
    logger: Logger? = null,
    configure: HttpClientConfig<*>.() -> Unit = {},
): HttpClient = httpClient(httpClientEngineFactory(), baseUrl, tokenProvider, logger, configure)

internal fun httpClient(
    engine: HttpClientEngineFactory<*>,
    baseUrl: String,
    tokenProvider: AuthTokenProvider? = null,
    logger: Logger? = null,
    configure: HttpClientConfig<*>.() -> Unit = {},
): HttpClient =
    HttpClient(engine) {
        install(ContentNegotiation) {
            json(networkJson)
        }
        install(HttpTimeout) {
            connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
            requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        }
        install(HttpRequestRetry) {
            maxRetries = MAX_RETRIES
            retryIf { request, response ->
                request.method.isIdempotentForRetry() && response.status.value in 502..504
            }
            retryOnExceptionIf { request, cause ->
                request.method.isIdempotentForRetry() && cause.isRecoverableTransportFailure()
            }
            exponentialDelay()
        }
        if (tokenProvider != null) {
            install(Auth) {
                bearer {
                    loadTokens {
                        tokenProvider.accessToken()?.let { BearerTokens(it, null) }
                    }
                    refreshTokens {
                        tokenProvider.refreshToken()?.let { BearerTokens(it, null) }
                    }
                }
            }
        }
        if (logger != null) {
            install(Logging) {
                this.logger =
                    object : KtorLogger {
                        override fun log(message: String) {
                            logger.info { message }
                        }
                    }
                level = KtorLogLevel.INFO
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
            }
        }
        defaultRequest {
            url(baseUrl)
        }
        configure()
    }

private fun HttpMethod.isIdempotentForRetry(): Boolean = this == HttpMethod.Get || this == HttpMethod.Head

private fun Throwable.isRecoverableTransportFailure(): Boolean =
    this is HttpRequestTimeoutException ||
        this is ConnectTimeoutException ||
        this is SocketTimeoutException ||
        this is IOException
