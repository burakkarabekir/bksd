package com.bksd.sample.composeapp

import androidx.paging.PagingData
import com.bksd.foundation.map
import com.bksd.network.httpClient
import com.bksd.network.safeCall
import com.bksd.paging.OffsetPage
import com.bksd.paging.offsetPager
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

private const val PAGE_SIZE = 20

@Serializable
internal data class Product(
    val id: Int,
    val title: String,
    val description: String,
)

@Serializable
internal data class ProductsResponse(
    val products: List<Product>,
    val total: Int,
)

internal fun productsClient(): HttpClient = httpClient(baseUrl = "https://dummyjson.com/")

internal fun productsPager(client: HttpClient): Flow<PagingData<Product>> =
    offsetPager(pageSize = PAGE_SIZE) { offset, limit ->
        safeCall<ProductsResponse> {
            client.get("products") {
                parameter("limit", limit)
                parameter("skip", offset)
            }
        }.map { response -> OffsetPage(items = response.products, total = response.total) }
    }
