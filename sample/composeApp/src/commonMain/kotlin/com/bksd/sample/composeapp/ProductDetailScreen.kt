package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.ErrorView
import com.bksd.components.LoadingView
import com.bksd.components.Screen
import com.bksd.components.TopBar
import com.bksd.design.tokens.Tokens
import com.bksd.navigation.ui.sharedBounds

@Composable
internal fun ProductDetailScreen(
    productId: Int,
    state: ProductDetailState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Screen(
        topBar = {
            TopBar(
                title = "Product",
                navigation = { Button(text = "Back", onClick = onBack, style = ButtonStyle.Ghost) },
            )
        },
    ) { padding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .sharedBounds(key = productSharedKey(productId)),
        ) {
            when (state) {
                ProductDetailState.Loading -> {
                    LoadingView()
                }

                ProductDetailState.Failed -> {
                    ErrorView(title = "Couldn't load this product", onAction = onRetry)
                }

                is ProductDetailState.Loaded -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(Tokens.spacing.space4),
                        verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
                    ) {
                        BasicText(
                            text = state.product.title,
                            style = Tokens.typography.headlineSmall.copy(color = Tokens.colors.onBackground),
                        )
                        BasicText(
                            text = state.product.description,
                            style = Tokens.typography.bodyLarge.copy(color = Tokens.colors.onSurfaceVariant),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProductDetailScreenPreview() {
    ProductDetailScreen(
        productId = 1,
        state =
            ProductDetailState.Loaded(
                Product(id = 1, title = "Red Lipstick", description = "A classic bold choice."),
            ),
        onBack = {},
        onRetry = {},
    )
}
