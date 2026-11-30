package com.bksd.sample.composeapp

import androidx.paging.PagingData
import androidx.paging.map
import com.bksd.foundation.Fault
import com.bksd.foundation.Outcome
import com.bksd.foundation.map
import com.bksd.network.safeCall
import com.bksd.paging.OffsetPage
import com.bksd.paging.cachedOffsetPager
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private const val PAGE_SIZE = 20

@Serializable
internal data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
)

@Serializable
internal data class ProductsResponse(
    val products: List<ProductDto>,
    val total: Int,
)

internal data class Product(
    val id: Int,
    val title: String,
    val description: String,
)

private fun ProductDto.toEntity(position: Int): ProductEntity =
    ProductEntity(id = id, title = title, description = description, position = position)

private fun ProductEntity.toProduct(): Product = Product(id = id, title = title, description = description)

private fun ProductDto.toProduct(): Product = Product(id = id, title = title, description = description)

internal suspend fun productDetail(
    id: Int,
    client: HttpClient,
    database: ProductsDatabase,
): Outcome<Product, Fault> {
    database.products().byId(id)?.let { return Outcome.Success(it.toProduct()) }
    return safeCall<ProductDto> { client.get("products/$id") }.map { it.toProduct() }
}

internal fun productsPager(
    client: HttpClient,
    database: ProductsDatabase,
): Flow<PagingData<Product>> {
    val dao = database.products()
    return cachedOffsetPager(
        pageSize = PAGE_SIZE,
        fetch = { offset, limit ->
            safeCall<ProductsResponse> {
                client.get("products") {
                    parameter("limit", limit)
                    parameter("skip", offset)
                }
            }.map { response ->
                OffsetPage(
                    items = response.products.mapIndexed { index, dto -> dto.toEntity(position = offset + index) },
                    total = response.total,
                )
            }
        },
        cachedCount = dao::count,
        writePage = { items, replaceAll -> if (replaceAll) dao.replaceAll(items) else dao.insertAll(items) },
        cachedPagingSource = dao::pagingSource,
    ).map { page -> page.map { entity -> entity.toProduct() } }
}
