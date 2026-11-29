package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.ListItem
import com.bksd.components.Screen
import com.bksd.components.TopBar
import com.bksd.network.NetworkFault
import com.bksd.paging.ui.PagedColumn
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun ProductsScreen(
    products: LazyPagingItems<Product>,
    onBack: () -> Unit,
) {
    Screen(
        topBar = {
            TopBar(
                title = "Paged list",
                navigation = { Button(text = "Back", onClick = onBack, style = ButtonStyle.Ghost) },
            )
        },
    ) {
        PagedColumn(
            items = products,
            modifier = Modifier.fillMaxSize(),
            refreshable = true,
            emptyTitle = "No products",
            errorTitle = { fault -> if (fault == NetworkFault.NoConnection) "You're offline" else null },
            key = { product -> product.id },
        ) { product ->
            ListItem(headline = product.title, supportingText = product.description)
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
        ).collectAsLazyPagingItems()
    ProductsScreen(products = products, onBack = {})
}
