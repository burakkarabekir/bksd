package com.bksd.network

import com.bksd.foundation.Outcome
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.ContentConvertException
import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.typeInfo
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Runs [request] and maps the outcome: 2xx parses [T] (parse failure →
 * [NetworkFault.Serialization]); non-2xx maps by status group with the error
 * body's code; transport failures map to NoConnection/Timeout; cancellation
 * rethrows; anything else → Unknown.
 */
public suspend inline fun <reified T> safeCall(
    crossinline request: suspend () -> HttpResponse,
): Outcome<T, NetworkFault> = safeCallWith(typeInfo<T>()) { request() }

@PublishedApi
@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> safeCallWith(
    type: TypeInfo,
    request: suspend () -> HttpResponse,
): Outcome<T, NetworkFault> {
    val response =
        try {
            request()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: HttpRequestTimeoutException) {
            return Outcome.Failure(NetworkFault.Timeout)
        } catch (_: ConnectTimeoutException) {
            return Outcome.Failure(NetworkFault.Timeout)
        } catch (_: SocketTimeoutException) {
            return Outcome.Failure(NetworkFault.Timeout)
        } catch (_: IOException) {
            return Outcome.Failure(NetworkFault.NoConnection)
        } catch (unmapped: Throwable) {
            return Outcome.Failure(NetworkFault.Unknown(unmapped.message))
        }
    if (!response.status.isSuccessValue()) {
        return Outcome.Failure(response.toFault())
    }
    return try {
        @Suppress("UNCHECKED_CAST")
        Outcome.Success(response.body(type) as T)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: ContentConvertException) {
        Outcome.Failure(NetworkFault.Serialization)
    } catch (_: SerializationException) {
        Outcome.Failure(NetworkFault.Serialization)
    }
}

@PublishedApi
internal fun io.ktor.http.HttpStatusCode.isSuccessValue(): Boolean = value in 200..299

internal suspend fun HttpResponse.toFault(): NetworkFault {
    val code = errorBodyCode()
    return when (val status = status.value) {
        401 -> NetworkFault.Unauthorized(code)
        403 -> NetworkFault.Forbidden(code)
        404 -> NetworkFault.NotFound(code)
        in 400..499 -> NetworkFault.Client(status, code)
        in 500..599 -> NetworkFault.Server(status, code)
        else -> NetworkFault.Unknown("Unexpected status $status")
    }
}

private suspend fun HttpResponse.errorBodyCode(): String? =
    try {
        networkJson.decodeFromString(ErrorBody.serializer(), bodyAsText()).code
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: SerializationException) {
        null
    } catch (_: IOException) {
        null
    }
