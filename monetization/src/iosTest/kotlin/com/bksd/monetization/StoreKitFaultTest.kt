package com.bksd.monetization

import assertk.assertThat
import assertk.assertions.isEqualTo
import platform.StoreKit.SKErrorCode
import kotlin.test.Test

class StoreKitFaultTest {
    @Test
    fun `codes map to store faults`() {
        assertThat(storeKitFault(SKErrorCode.SKErrorPaymentCancelled.value, null, "p")).isEqualTo(StoreFault.Cancelled)
        assertThat(
            storeKitFault(SKErrorCode.SKErrorPaymentNotAllowed.value, "off", "p"),
        ).isEqualTo(StoreFault.NotAvailable("off"))
        assertThat(
            storeKitFault(SKErrorCode.SKErrorCloudServiceNetworkConnectionFailed.value, null, "p"),
        ).isEqualTo(StoreFault.Network)
        assertThat(
            storeKitFault(SKErrorCode.SKErrorStoreProductNotAvailable.value, null, "p"),
        ).isEqualTo(StoreFault.ProductNotFound("p"))
        assertThat(storeKitFault(SKErrorCode.SKErrorUnknown.value, "x", "p")).isEqualTo(StoreFault.Unknown("x"))
    }
}
