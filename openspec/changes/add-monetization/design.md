# Design

## Modules

- `monetization/` — package `com.bksd.monetization`, kmp.library (no Compose) + publish + ktlint + detekt + kover. `api(projects.foundation)`, `api(kotlinx-coroutines)`; androidMain `implementation(billing 9.1.0)`.
- `monetization/testing/` — `api(projects.monetization)`; `FakeStore`.

## Public API

```kotlin
public enum class ProductType { OneTime, Subscription }
public data class Product(val id: String, val type: ProductType, val title: String, val description: String, val price: String)
public enum class PurchaseState { Purchased, Pending }
public data class Purchase(val productId: String, val token: String, val state: PurchaseState)
public sealed interface StoreFault : Fault { NotAvailable(message: String?), Cancelled, ProductNotFound(id), AlreadyOwned, Network, Unknown(message: String?) }
public interface Store { products(ids: Set<String>); purchase(product: Product); ownedPurchases() }   // all suspend, Outcome<_, StoreFault>
public class Entitlements(store: Store, grants: Map<String, String>) {
    public val active: StateFlow<Set<String>>
    public suspend fun refresh(): Outcome<Set<String>, StoreFault>
    public suspend fun purchase(product: Product): Outcome<Set<String>, StoreFault>
}
public fun playStore(context: Context, currentActivity: () -> Activity?): Store          // androidMain
public fun appStore(): Store                                                             // iosMain
```

`products` returns `ProductNotFound(id)` for the first requested id the store does not return.

## Android (`PlayStore`)

- `BillingClient.newBuilder(context).setListener(purchasesUpdated).enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()).enableAutoServiceReconnection().build()`; `connect()` suspends on `startConnection` once per adapter (re-entrant via a mutex).
- `products`: two `queryProductDetailsAsync` calls (INAPP, SUBS) suspended with `suspendCancellableCoroutine`; details cached by id for `purchase`.
- `purchase`: needs `currentActivity()` (null → `NotAvailable`); one in-flight purchase at a time (`CompletableDeferred` completed by the purchases listener); subscription offer token = first offer; on `PURCHASED` and not acknowledged → `acknowledgePurchase`.
- `ownedPurchases`: `queryPurchasesAsync` for INAPP and SUBS.
- `billingFault(code, message): StoreFault?` (null for OK) — pure, host-tested.

## iOS (`AppStore`)

- `SKPaymentQueue.canMakePayments()` false → `NotAvailable`.
- `products`: `SKProductsRequest(productIdentifiers)` with a retained delegate object; price formatted with `NSNumberFormatter` (currency style, product's `priceLocale`); `subscriptionPeriod != null` → Subscription.
- One `TransactionObserver : NSObject, SKPaymentTransactionObserverProtocol` added to the default queue on first use; routes `updatedTransactions` to the pending purchase continuation by product id (Purchased → finish + `Purchase`; Failed → finish + `storeKitFault(code)`; Restored → collected by restore) and completes restore on `paymentQueueRestoreCompletedTransactionsFinished` / `restoreCompletedTransactionsFailedWithError`.
- `storeKitFault(code: Long, message: String?): StoreFault` — pure (cancelled → Cancelled, payment not allowed / cloud service permission denied → NotAvailable, network-ish codes → Network, else Unknown).

## Testing

- `EntitlementsTest` (common; host + iOS) with `FakeStore`: purchase unlocks; pending grants nothing; refresh re-derives (revoked purchase disappears); faults pass through and leave state unchanged.
- `BillingFaultTest` (androidHostTest) and `StoreKitFaultTest` (iosTest): code mapping.
- `FakeStoreTest`.
- Emulator: Premium demo unlocks and restores; "Check Google Play" reports a typed fault (no account / product).

## Apply-time findings

- Kotlin/Native maps StoreKit's `NS_ENUM`s to enum classes (`SKErrorCode.X.value`, `SKPaymentTransactionState.X`), and an Objective-C subclass's companion cannot hold fields, so the shared transaction observer is a top-level lazy value.
- On the emulator (Play Store installed, no billing-capable account) the client's initial setup succeeds and the first query's auto-reconnect fails with `BILLING_UNAVAILABLE`, surfacing as `SERVICE_DISCONNECTED`. That code now maps to `NotAvailable(message)` rather than `Network` (only `NETWORK_ERROR`/`SERVICE_TIMEOUT` are network faults); the sample reports "billing unavailable (Service connection is disconnected.)".
- Verified: demo-store purchase unlocks Premium in the sample and Settings reflects it; the Play adapter connects and returns a typed fault. Unverified (needs store accounts and configured products): real Play and App Store purchase sheets, acknowledgement and restore.
