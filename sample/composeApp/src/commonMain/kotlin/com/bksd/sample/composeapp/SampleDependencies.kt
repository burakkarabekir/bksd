package com.bksd.sample.composeapp

import androidx.compose.runtime.Stable
import com.bksd.network.httpClient
import io.ktor.client.HttpClient

@Stable
class SampleDependencies(
    val productsDatabase: ProductsDatabase,
    val httpClient: HttpClient = httpClient(baseUrl = "https://dummyjson.com/"),
)
