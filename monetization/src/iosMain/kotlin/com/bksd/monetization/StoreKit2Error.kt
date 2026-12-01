package com.bksd.monetization

/** What went wrong in a [StoreKit2Bridge] call. */
public enum class StoreKit2ErrorKind { NotAvailable, Cancelled, ProductNotFound, Network, Unknown }

/** A failed [StoreKit2Bridge] call; [message] is the store's own wording when it has one. */
public class StoreKit2Error(
    public val kind: StoreKit2ErrorKind,
    public val message: String?,
)

internal fun StoreKit2Error.toFault(productId: String?): StoreFault =
    when (kind) {
        StoreKit2ErrorKind.NotAvailable -> {
            StoreFault.NotAvailable(message)
        }

        StoreKit2ErrorKind.Cancelled -> {
            StoreFault.Cancelled
        }

        StoreKit2ErrorKind.ProductNotFound -> {
            productId?.let { StoreFault.ProductNotFound(it) }
                ?: StoreFault.Unknown(message)
        }

        StoreKit2ErrorKind.Network -> {
            StoreFault.Network
        }

        StoreKit2ErrorKind.Unknown -> {
            StoreFault.Unknown(message)
        }
    }
