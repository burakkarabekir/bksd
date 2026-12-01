package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import com.bksd.components.BarScrollMode
import com.bksd.components.ListItem
import com.bksd.components.Screen
import com.bksd.components.SnackbarHost
import com.bksd.components.SnackbarHostState
import com.bksd.components.TopBar
import com.bksd.components.barScroll
import com.bksd.components.rememberBarScrollState
import com.bksd.design.tokens.Tokens
import com.bksd.foundation.Fault
import com.bksd.navigation.ui.sharedBounds
import com.bksd.network.NetworkFault
import com.bksd.paging.ui.PagedColumn
import com.bksd.paging.ui.PagedItems
import com.bksd.paging.ui.collectAsPagedItems
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun ProductsScreen(
    products: PagedItems<Product>,
    snackbarHostState: SnackbarHostState,
    onRefreshError: (Fault?) -> Unit,
    onOpenProduct: (id: Int) -> Unit,
) {
    val barScroll =
        rememberBarScrollState(
            mode = BarScrollMode.ExpandAtTop,
            collapseDistance =
                Tokens.spacing.space7 * 2,
        )
    Screen(
        modifier = Modifier.barScroll(barScroll),
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
        topBar = {
            TopBar(title = "Products", largeTitle = true, scrollState = barScroll)
        },
    ) { padding ->
        PagedColumn(
            items = products,
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            refreshable = true,
            emptyTitle = "No products",
            errorTitle = { fault -> if (fault == NetworkFault.NoConnection) "You're offline" else null },
            key = { product -> product.id },
            onRefreshError = onRefreshError,
        ) { product ->
            ListItem(
                headline = product.title,
                supportingText = product.description,
                modifier = Modifier.sharedBounds(key = productSharedKey(product.id)),
                onClick = { onOpenProduct(product.id) },
            )
        }
    }
}

@Preview
@Composable
private fun ProductsScreenPreview() {
    val products =
        flowOf(
            PagingData.from(
                List(5) { Product(id = it, title = "Product ${it + 1}", description = "A sample product") },
            ),
        ).collectAsPagedItems()
    ProductsScreen(
        products = products,
        snackbarHostState = remember { SnackbarHostState() },
        onRefreshError = {},
        onOpenProduct = {},
    )
}
