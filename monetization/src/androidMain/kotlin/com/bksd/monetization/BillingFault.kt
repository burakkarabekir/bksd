package com.bksd.monetization

import com.android.billingclient.api.BillingClient.BillingResponseCode

internal fun billingFault(
    code: Int,
    message: String?,
): StoreFault? =
    when (code) {
        BillingResponseCode.OK -> null

        BillingResponseCode.USER_CANCELED -> StoreFault.Cancelled

        BillingResponseCode.ITEM_ALREADY_OWNED -> StoreFault.AlreadyOwned

        BillingResponseCode.BILLING_UNAVAILABLE,
        BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingResponseCode.FEATURE_NOT_SUPPORTED,
        -> StoreFault.NotAvailable(message)

        BillingResponseCode.NETWORK_ERROR,
        BillingResponseCode.SERVICE_DISCONNECTED,
        BillingResponseCode.SERVICE_TIMEOUT,
        -> StoreFault.Network

        else -> StoreFault.Unknown(message)
    }
