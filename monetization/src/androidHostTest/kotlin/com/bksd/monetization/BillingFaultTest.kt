package com.bksd.monetization

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.android.billingclient.api.BillingClient.BillingResponseCode
import kotlin.test.Test

class BillingFaultTest {
    @Test
    fun `codes map to store faults`() {
        assertThat(billingFault(BillingResponseCode.OK, null)).isNull()
        assertThat(billingFault(BillingResponseCode.USER_CANCELED, null)).isEqualTo(StoreFault.Cancelled)
        assertThat(billingFault(BillingResponseCode.ITEM_ALREADY_OWNED, null)).isEqualTo(StoreFault.AlreadyOwned)
        assertThat(
            billingFault(BillingResponseCode.BILLING_UNAVAILABLE, "no account"),
        ).isEqualTo(StoreFault.NotAvailable("no account"))
        assertThat(
            billingFault(BillingResponseCode.SERVICE_DISCONNECTED, "gone"),
        ).isEqualTo(StoreFault.NotAvailable("gone"))
        assertThat(billingFault(BillingResponseCode.NETWORK_ERROR, null)).isEqualTo(StoreFault.Network)
        assertThat(billingFault(BillingResponseCode.DEVELOPER_ERROR, "bad")).isEqualTo(StoreFault.Unknown("bad"))
    }
}
