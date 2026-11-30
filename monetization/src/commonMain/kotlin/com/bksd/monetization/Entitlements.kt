package com.bksd.monetization

import com.bksd.foundation.Outcome
import com.bksd.foundation.map
import com.bksd.foundation.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app's active entitlement ids, derived from [store]: each completed purchase of a
 * product in [grants] (product id → entitlement id) activates that entitlement. The store
 * is the source of truth; nothing is persisted, so call [refresh] at startup.
 */
public class Entitlements(
    private val store: Store,
    private val grants: Map<String, String>,
) {
    private val state = MutableStateFlow(emptySet<String>())

    /** The active entitlement ids. */
    public val active: StateFlow<Set<String>> = state.asStateFlow()

    /** Re-derives [active] from the store's owned purchases. */
    public suspend fun refresh(): Outcome<Set<String>, StoreFault> =
        store
            .ownedPurchases()
            .map { purchases -> purchases.grantedEntitlements() }
            .onSuccess { state.value = it }

    /** Buys [product]; a completed purchase activates its entitlement at once. */
    public suspend fun purchase(product: Product): Outcome<Set<String>, StoreFault> =
        store
            .purchase(product)
            .map { purchase -> state.value + listOf(purchase).grantedEntitlements() }
            .onSuccess { state.value = it }

    private fun List<Purchase>.grantedEntitlements(): Set<String> =
        filter { it.state == PurchaseState.Purchased }.mapNotNull { grants[it.productId] }.toSet()
}
