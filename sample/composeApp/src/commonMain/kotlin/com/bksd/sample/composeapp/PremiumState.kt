package com.bksd.sample.composeapp

import androidx.compose.runtime.Immutable
import com.bksd.monetization.Product

@Immutable
internal data class PremiumState(
    val product: Product?,
    val premiumActive: Boolean,
    val busy: Boolean,
    val message: String?,
)
