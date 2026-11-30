package com.bksd.monetization

/** Whether a product is bought once or renews. */
public enum class ProductType { OneTime, Subscription }

/** A store product; [price] is already formatted by the store for the user's locale. */
public data class Product(
    public val id: String,
    public val type: ProductType,
    public val title: String,
    public val description: String,
    public val price: String,
)
