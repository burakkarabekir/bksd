package com.bksd.monetization

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

private val monthly = Product("monthly", ProductType.Subscription, "Monthly", "Premium for a month", "$4.99")
private val owned = Purchase("monthly", "tx-1", PurchaseState.Purchased)

private class FakeBridge(
    private val products: List<Product> = listOf(monthly),
    private val productsError: StoreKit2Error? = null,
    private val purchase: Purchase? = owned,
    private val purchaseError: StoreKit2Error? = null,
    private val ownedError: StoreKit2Error? = null,
) : StoreKit2Bridge {
    val purchasedIds = mutableListOf<String>()

    override fun products(
        ids: Set<String>,
        onResult: (products: List<Product>, error: StoreKit2Error?) -> Unit,
    ) = onResult(products.filter { it.id in ids }, productsError)

    override fun purchase(
        productId: String,
        onResult: (purchase: Purchase?, error: StoreKit2Error?) -> Unit,
    ) {
        purchasedIds += productId
        onResult(purchase.takeIf { purchaseError == null }, purchaseError)
    }

    override fun ownedPurchases(onResult: (purchases: List<Purchase>, error: StoreKit2Error?) -> Unit) =
        onResult(if (ownedError == null) listOf(owned) else emptyList(), ownedError)
}

class StoreKit2StoreTest {
    @Test
    fun `known products are returned`() =
        runTest {
            val result = appStore(FakeBridge()).products(setOf("monthly"))
            assertThat(result).isEqualTo(Outcome.Success(listOf(monthly)))
        }

    @Test
    fun `an id the store left out is reported as not found`() =
        runTest {
            val result = appStore(FakeBridge()).products(setOf("monthly", "yearly"))
            assertThat(result).isEqualTo(Outcome.Failure(StoreFault.ProductNotFound("yearly")))
        }

    @Test
    fun `a products error maps to its fault`() =
        runTest {
            val bridge = FakeBridge(productsError = StoreKit2Error(StoreKit2ErrorKind.Network, "offline"))
            assertThat(appStore(bridge).products(setOf("monthly"))).isEqualTo(Outcome.Failure(StoreFault.Network))
        }

    @Test
    fun `a purchase goes to the bridge by product id`() =
        runTest {
            val bridge = FakeBridge()
            assertThat(appStore(bridge).purchase(monthly)).isEqualTo(Outcome.Success(owned))
            assertThat(bridge.purchasedIds).containsExactly("monthly")
        }

    @Test
    fun `a pending purchase is a success`() =
        runTest {
            val pending = Purchase("monthly", "", PurchaseState.Pending)
            assertThat(appStore(FakeBridge(purchase = pending)).purchase(monthly)).isEqualTo(Outcome.Success(pending))
        }

    @Test
    fun `closing the sheet is cancelled`() =
        runTest {
            val bridge = FakeBridge(purchaseError = StoreKit2Error(StoreKit2ErrorKind.Cancelled, null))
            assertThat(appStore(bridge).purchase(monthly)).isEqualTo(Outcome.Failure(StoreFault.Cancelled))
        }

    @Test
    fun `an unknown product on purchase names the product`() =
        runTest {
            val bridge = FakeBridge(purchaseError = StoreKit2Error(StoreKit2ErrorKind.ProductNotFound, null))
            assertThat(
                appStore(bridge).purchase(monthly),
            ).isEqualTo(Outcome.Failure(StoreFault.ProductNotFound("monthly")))
        }

    @Test
    fun `neither purchase nor error is unknown`() =
        runTest {
            val result = appStore(FakeBridge(purchase = null)).purchase(monthly)
            assertThat(result).isEqualTo(Outcome.Failure(StoreFault.Unknown(message = null)))
        }

    @Test
    fun `owned purchases come from the bridge`() =
        runTest {
            assertThat(appStore(FakeBridge()).ownedPurchases()).isEqualTo(Outcome.Success(listOf(owned)))
        }

    @Test
    fun `an owned purchases error maps to its fault`() =
        runTest {
            val bridge = FakeBridge(ownedError = StoreKit2Error(StoreKit2ErrorKind.NotAvailable, "no account"))
            assertThat(
                appStore(bridge).ownedPurchases(),
            ).isEqualTo(Outcome.Failure(StoreFault.NotAvailable("no account")))
        }
}
