package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
internal fun ProductsRoot(onBack: () -> Unit) {
    val client = remember { productsClient() }
    DisposableEffect(client) { onDispose { client.close() } }
    val products = remember(client) { productsPager(client) }.collectAsLazyPagingItems()
    ProductsScreen(products = products, onBack = onBack)
}
