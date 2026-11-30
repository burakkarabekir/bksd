package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.bksd.components.SnackbarHostState
import com.bksd.paging.ui.collectAsPagedItems

private const val REFRESH_FAILED_MESSAGE = "Showing saved products. Refresh failed."

@Composable
internal fun ProductsRoot(
    dependencies: SampleDependencies,
    onOpenProduct: (id: Int) -> Unit,
) {
    val products =
        remember(dependencies) {
            productsPager(dependencies.httpClient, dependencies.productsDatabase)
        }.collectAsPagedItems()
    val snackbarHostState = remember { SnackbarHostState() }
    ProductsScreen(
        products = products,
        snackbarHostState = snackbarHostState,
        onRefreshError = { snackbarHostState.show(REFRESH_FAILED_MESSAGE) },
        onOpenProduct = onOpenProduct,
    )
}
