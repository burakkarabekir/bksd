package com.bksd.monetization

/** Whether the store completed a purchase or still waits for payment. */
public enum class PurchaseState { Purchased, Pending }

/** An owned purchase; [token] is the store's purchase token or transaction id. */
public data class Purchase(
    public val productId: String,
    public val token: String,
    public val state: PurchaseState,
)
