package com.bksd.sample.composeapp

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface ProductDetailState {
    data object Loading : ProductDetailState

    data class Loaded(
        val product: Product,
    ) : ProductDetailState

    data object Failed : ProductDetailState
}
