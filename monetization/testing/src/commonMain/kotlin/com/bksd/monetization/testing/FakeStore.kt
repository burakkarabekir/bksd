package com.bksd.monetization.testing

import com.bksd.foundation.Outcome
import com.bksd.monetization.Product
import com.bksd.monetization.Purchase
import com.bksd.monetization.PurchaseState
import com.bksd.monetization.Store
import com.bksd.monetization.StoreFault

/**
 * A [Store] for tests and demos. [catalog] lists the products it knows; [owned] is what
 * [ownedPurchases] returns; [nextPurchaseResult], when set, overrides the next purchase
 * (otherwise purchases succeed and are added to [owned]).
 */
public class FakeStore(
    public var catalog: List<Product> = emptyList(),
    public var owned: List<Purchase> = emptyList(),
    public var nextPurchaseResult: Outcome<Purchase, StoreFault>? = null,
    public var unavailable: StoreFault? = null,
) : Store {
    override suspend fun products(ids: Set<String>): Outcome<List<Product>, StoreFault> {
        unavailable?.let { return Outcome.Failure(it) }
        val missing = ids.firstOrNull { id -> catalog.none { it.id == id } }
        return if (missing != null) {
            Outcome.Failure(StoreFault.ProductNotFound(missing))
        } else {
            Outcome.Success(catalog.filter { it.id in ids })
        }
    }

    override suspend fun purchase(product: Product): Outcome<Purchase, StoreFault> {
        unavailable?.let { return Outcome.Failure(it) }
        nextPurchaseResult?.let { result ->
            nextPurchaseResult = null
            return result
        }
        if (owned.any { it.productId == product.id && it.state == PurchaseState.Purchased }) {
            return Outcome.Failure(StoreFault.AlreadyOwned)
        }
        val purchase = Purchase(product.id, token = "fake-${product.id}", state = PurchaseState.Purchased)
        owned = owned + purchase
        return Outcome.Success(purchase)
    }

    override suspend fun ownedPurchases(): Outcome<List<Purchase>, StoreFault> =
        unavailable?.let { Outcome.Failure(it) } ?: Outcome.Success(owned)
}
