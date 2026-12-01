package com.bksd.monetization

/**
 * The StoreKit 2 calls [appStore] needs, implemented in Swift because StoreKit 2 has no
 * Objective-C interface. bksd ships an implementation as source,
 * `monetization/swift/BksdStoreKit2Bridge.swift`; add it to the app's Xcode target.
 *
 * Every function reports exactly once through its callback, on any thread: the value with a
 * null error, or an error.
 */
public interface StoreKit2Bridge {
    /** Loads the products with [ids]; ids the App Store does not know are left out. */
    public fun products(
        ids: Set<String>,
        onResult: (products: List<Product>, error: StoreKit2Error?) -> Unit,
    )

    /**
     * Shows the purchase sheet for [productId]. Reports a [PurchaseState.Pending] purchase
     * when payment waits for approval and [StoreKit2ErrorKind.Cancelled] when the user
     * closes the sheet. Only verified transactions are reported, and they are finished.
     */
    public fun purchase(
        productId: String,
        onResult: (purchase: Purchase?, error: StoreKit2Error?) -> Unit,
    )

    /** The user's current verified entitlements. */
    public fun ownedPurchases(onResult: (purchases: List<Purchase>, error: StoreKit2Error?) -> Unit)
}
