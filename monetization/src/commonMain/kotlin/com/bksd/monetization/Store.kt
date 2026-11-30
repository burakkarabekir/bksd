package com.bksd.monetization

import com.bksd.foundation.Outcome

/** One app store: Google Play on Android ([playStore]), the App Store on iOS ([appStore]). */
public interface Store {
    /** The products with [ids]; fails with [StoreFault.ProductNotFound] for the first id the store does not know. */
    public suspend fun products(ids: Set<String>): Outcome<List<Product>, StoreFault>

    /** Shows the store's purchase sheet for [product]. */
    public suspend fun purchase(product: Product): Outcome<Purchase, StoreFault>

    /** Everything the user owns, including pending purchases (restore). */
    public suspend fun ownedPurchases(): Outcome<List<Purchase>, StoreFault>
}
