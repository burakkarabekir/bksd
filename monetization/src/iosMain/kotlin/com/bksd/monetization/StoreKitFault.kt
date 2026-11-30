package com.bksd.monetization

import platform.StoreKit.SKErrorCode

internal fun storeKitFault(
    code: Long,
    message: String?,
    productId: String?,
): StoreFault =
    when (code) {
        SKErrorCode.SKErrorPaymentCancelled.value -> {
            StoreFault.Cancelled
        }

        SKErrorCode.SKErrorPaymentNotAllowed.value,
        SKErrorCode.SKErrorCloudServicePermissionDenied.value,
        SKErrorCode.SKErrorCloudServiceRevoked.value,
        -> {
            StoreFault.NotAvailable(message)
        }

        SKErrorCode.SKErrorCloudServiceNetworkConnectionFailed.value -> {
            StoreFault.Network
        }

        SKErrorCode.SKErrorStoreProductNotAvailable.value -> {
            productId?.let { StoreFault.ProductNotFound(it) } ?: StoreFault.Unknown(message)
        }

        else -> {
            StoreFault.Unknown(message)
        }
    }
