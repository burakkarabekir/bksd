package com.bksd.sample.composeapp

import com.bksd.monetization.Product
import com.bksd.monetization.ProductType
import com.bksd.monetization.testing.FakeStore

internal const val PREMIUM_PRODUCT_ID = "premium_lifetime"
internal const val PREMIUM_ENTITLEMENT = "premium"

internal val premiumProduct =
    Product(
        id = PREMIUM_PRODUCT_ID,
        type = ProductType.OneTime,
        title = "bksd Premium",
        description = "Unlocks the premium badge in Settings",
        price = "$4.99",
    )

internal val demoStore = FakeStore(catalog = listOf(premiumProduct))
