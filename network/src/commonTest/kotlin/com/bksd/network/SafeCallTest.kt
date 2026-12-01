package com.bksd.network

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertFailsWith

@Serializable
private data class Product(
    val id: Int,
    val title: String,
)

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

private fun client(
    status: HttpStatusCode,
    body: String,
): HttpClient =
    HttpClient(MockEngine { respond(content = body, status = status, headers = jsonHeaders) }) {
        install(ContentNegotiation) { json(networkJson) }
    }

class SafeCallTest {
    @Test
    fun `2xx parses the body`() =
        runTest {
            val http = client(HttpStatusCode.OK, """{"id":1,"title":"Phone"}""")
            val result = safeCall<Product> { http.get("/products/1") }
            assertThat(result).isEqualTo(Outcome.Success(Product(id = 1, title = "Phone")))
        }

    @Test
    fun `malformed 2xx body maps to Serialization`() =
        runTest {
            val http = client(HttpStatusCode.OK, """{"unexpected": true}""")
            val result = safeCall<Product> { http.get("/products/1") }
            assertThat(result).isEqualTo(Outcome.Failure(NetworkFault.Serialization))
        }

    @Test
    fun `statuses map to grouped faults with the body code`() =
        runTest {
            suspend fun faultFor(
                status: HttpStatusCode,
                body: String = """{"code":"oops"}""",
            ): NetworkFault {
                val http = client(status, body)
                return (safeCall<Product> { http.get("/x") } as Outcome.Failure).error
            }

            assertThat(faultFor(HttpStatusCode.Unauthorized)).isEqualTo(NetworkFault.Unauthorized("oops"))
            assertThat(faultFor(HttpStatusCode.Forbidden)).isEqualTo(NetworkFault.Forbidden("oops"))
            assertThat(faultFor(HttpStatusCode.NotFound)).isEqualTo(NetworkFault.NotFound("oops"))
            assertThat(faultFor(HttpStatusCode.UnprocessableEntity)).isEqualTo(NetworkFault.Client(422, "oops"))
            assertThat(faultFor(HttpStatusCode.InternalServerError)).isEqualTo(NetworkFault.Server(500, "oops"))
            assertThat(faultFor(HttpStatusCode.BadGateway, body = "not json")).isEqualTo(NetworkFault.Server(502, null))
        }

    @Test
    fun `transport failures map to NoConnection`() =
        runTest {
            val http =
                HttpClient(MockEngine { throw IOException("down") }) {
                    install(ContentNegotiation) { json(networkJson) }
                }
            val result = safeCall<Product> { http.get("/x") }
            assertThat(result).isEqualTo(Outcome.Failure(NetworkFault.NoConnection))
        }

    @Test
    fun `cancellation propagates instead of mapping`() =
        runTest {
            assertFailsWith<CancellationException> {
                safeCall<Product> { throw CancellationException("cancelled") }
            }
        }
}
