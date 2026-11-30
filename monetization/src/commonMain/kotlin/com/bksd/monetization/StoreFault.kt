package com.bksd.monetization

import com.bksd.foundation.Fault

/** Why a store call failed. */
public sealed interface StoreFault : Fault {
    /** Billing is unavailable here (no store account, unsupported device, payments disabled). */
    public data class NotAvailable(
        public val message: String?,
    ) : StoreFault

    public data object Cancelled : StoreFault

    public data class ProductNotFound(
        public val id: String,
    ) : StoreFault

    public data object AlreadyOwned : StoreFault

    public data object Network : StoreFault

    public data class Unknown(
        public val message: String?,
    ) : StoreFault
}
