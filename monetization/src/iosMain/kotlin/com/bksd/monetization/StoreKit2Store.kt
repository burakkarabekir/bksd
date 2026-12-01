package com.bksd.monetization

import com.bksd.foundation.Outcome
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume

/**
 * A [Store] on StoreKit 2 through [bridge]. Use this when the app targets iOS 15 or later;
 * the parameterless [appStore] stays on StoreKit 1.
 */
public fun appStore(bridge: StoreKit2Bridge): Store = StoreKit2Store(bridge)

internal class StoreKit2Store(
    private val bridge: StoreKit2Bridge,
) : Store {
    private val purchasing = Mutex()

    override suspend fun products(ids: Set<String>): Outcome<List<Product>, StoreFault> {
        val (products, error) =
            suspendCancellableCoroutine { continuation ->
                bridge.products(ids) { products, error ->
                    if (continuation.isActive) continuation.resume(products to error)
                }
            }
        if (error != null) return Outcome.Failure(error.toFault(productId = null))
        val missing = ids.firstOrNull { id -> products.none { it.id == id } }
        return if (missing != null) Outcome.Failure(StoreFault.ProductNotFound(missing)) else Outcome.Success(products)
    }

    override suspend fun purchase(product: Product): Outcome<Purchase, StoreFault> =
        purchasing.withLock {
            suspendCancellableCoroutine { continuation ->
                bridge.purchase(product.id) { purchase, error ->
                    if (continuation.isActive) {
                        continuation.resume(
                            when {
                                error != null -> Outcome.Failure(error.toFault(product.id))
                                purchase != null -> Outcome.Success(purchase)
                                else -> Outcome.Failure(StoreFault.Unknown(message = null))
                            },
                        )
                    }
                }
            }
        }

    override suspend fun ownedPurchases(): Outcome<List<Purchase>, StoreFault> =
        suspendCancellableCoroutine { continuation ->
            bridge.ownedPurchases { purchases, error ->
                if (continuation.isActive) {
                    continuation.resume(
                        if (error !=
                            null
                        ) {
                            Outcome.Failure(error.toFault(productId = null))
                        } else {
                            Outcome.Success(purchases)
                        },
                    )
                }
            }
        }
}
