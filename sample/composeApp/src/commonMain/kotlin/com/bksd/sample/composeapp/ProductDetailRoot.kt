package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.bksd.foundation.Outcome

@Composable
internal fun ProductDetailRoot(
    id: Int,
    dependencies: SampleDependencies,
    onBack: () -> Unit,
) {
    var attempt by remember { mutableIntStateOf(0) }
    val state by produceState<ProductDetailState>(ProductDetailState.Loading, id, attempt) {
        value = ProductDetailState.Loading
        value =
            when (val outcome = productDetail(id, dependencies.httpClient, dependencies.productsDatabase)) {
                is Outcome.Success -> ProductDetailState.Loaded(outcome.value)
                is Outcome.Failure -> ProductDetailState.Failed
            }
    }
    ProductDetailScreen(productId = id, state = state, onBack = onBack, onRetry = { attempt++ })
}
