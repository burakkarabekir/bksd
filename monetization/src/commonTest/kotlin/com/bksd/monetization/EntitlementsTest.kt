package com.bksd.monetization

import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import com.bksd.monetization.testing.FakeStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class EntitlementsTest {
    private val premium = Product("premium_lifetime", ProductType.OneTime, "Premium", "All features", "$4.99")
    private val grants = mapOf("premium_lifetime" to "premium")

    @Test
    fun `a completed purchase unlocks its entitlement`() =
        runTest {
            val entitlements = Entitlements(FakeStore(catalog = listOf(premium)), grants)
            entitlements.purchase(premium)
            assertThat(entitlements.active.value).containsOnly("premium")
        }

    @Test
    fun `a pending purchase grants nothing`() =
        runTest {
            val store = FakeStore(owned = listOf(Purchase("premium_lifetime", "t", PurchaseState.Pending)))
            val entitlements = Entitlements(store, grants)
            entitlements.refresh()
            assertThat(entitlements.active.value).isEmpty()
        }

    @Test
    fun `refresh re-derives from the store`() =
        runTest {
            val store = FakeStore(owned = listOf(Purchase("premium_lifetime", "t", PurchaseState.Purchased)))
            val entitlements = Entitlements(store, grants)
            entitlements.refresh()
            assertThat(entitlements.active.value).containsOnly("premium")
            store.owned = emptyList()
            entitlements.refresh()
            assertThat(entitlements.active.value).isEmpty()
        }

    @Test
    fun `faults pass through and leave the state unchanged`() =
        runTest {
            val store = FakeStore(owned = listOf(Purchase("premium_lifetime", "t", PurchaseState.Purchased)))
            val entitlements = Entitlements(store, grants)
            entitlements.refresh()
            store.unavailable = StoreFault.Network
            assertThat(entitlements.refresh()).isEqualTo(Outcome.Failure(StoreFault.Network))
            assertThat(entitlements.active.value).containsOnly("premium")
        }
}
