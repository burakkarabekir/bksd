package com.bksd.monetization.testing

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import com.bksd.monetization.Product
import com.bksd.monetization.ProductType
import com.bksd.monetization.StoreFault
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class FakeStoreTest {
    private val premium = Product("premium", ProductType.OneTime, "Premium", "All features", "$4.99")

    @Test
    fun `configured result overrides the next purchase only`() =
        runTest {
            val store = FakeStore(catalog = listOf(premium), nextPurchaseResult = Outcome.Failure(StoreFault.Cancelled))
            assertThat(store.purchase(premium)).isEqualTo(Outcome.Failure(StoreFault.Cancelled))
            assertThat((store.purchase(premium) as Outcome.Success).value.productId).isEqualTo("premium")
            assertThat(store.purchase(premium)).isEqualTo(Outcome.Failure(StoreFault.AlreadyOwned))
        }

    @Test
    fun `unknown ids are not found`() =
        runTest {
            assertThat(FakeStore(catalog = listOf(premium)).products(setOf("premium", "gold")))
                .isEqualTo(Outcome.Failure(StoreFault.ProductNotFound("gold")))
        }
}
