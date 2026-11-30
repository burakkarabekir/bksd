# Decisions: add-monetization

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run.

## Summary

`:monetization` gives apps one purchase model on both stores: a `Store` interface (`products`, `purchase`, `ownedPurchases`) with typed `StoreFault`s, an `Entitlements` holder that turns owned purchases into the app's entitlement ids, a Google Play Billing 9.1.0 adapter and a StoreKit 1 adapter. `:monetization:testing` ships `FakeStore`. No backend: receipt validation and server-side entitlements stay with apps that have a backend.

## Decisions

### D1 - Store abstraction
- **Question**: What do screens and the entitlement logic depend on?
- **Decision**: `Store` with `suspend products(ids): Outcome<List<Product>, StoreFault>`, `purchase(product): Outcome<Purchase, StoreFault>`, `ownedPurchases(): Outcome<List<Purchase>, StoreFault>`. `Product(id, type, title, description, price)` (price already formatted by the store), `Purchase(productId, token, state)`, `StoreFault` = `NotAvailable`, `Cancelled`, `ProductNotFound(id)`, `AlreadyOwned`, `Network`, `Unknown(message)`.
- **Alternatives**: Exposing platform types (couples screens to each store).
- **Depends on**: -

### D2 - Entitlements
- **Question**: How do purchases become features?
- **Decision**: `Entitlements(store, grants: Map<productId, entitlementId>)` with `active: StateFlow<Set<String>>`, `refresh()` (from owned purchases) and `purchase(product)`; only completed purchases grant (pending ones do not). The store is the source of truth; nothing is persisted, so a restart re-reads it.
- **Alternatives**: Persisting entitlements locally (a second source of truth to keep honest).
- **Depends on**: D1

### D3 - Android adapter
- **Question**: Which billing integration?
- **Decision**: `playStore(context, currentActivity: () -> Activity?)` on Play Billing 9.1.0: auto-reconnecting client with pending purchases enabled for one-time products; queries one-time and subscription details; buys with the first offer token for subscriptions; acknowledges completed purchases; maps response codes in a pure, host-tested function.
- **Alternatives**: billing-ktx extensions (same calls; the adapter wraps callbacks itself to keep the mapping explicit).
- **Depends on**: D1

### D4 - iOS adapter
- **Question**: StoreKit 2 is Swift-only and cannot be called from Kotlin/Native. What ships?
- **Decision**: `appStore()` on StoreKit 1 (`SKProductsRequest`, `SKPaymentQueue`, a transaction observer): deprecated in iOS 18 but supported, and reachable from Kotlin. Products with a subscription period are subscriptions; transactions are finished after mapping; restore uses `restoreCompletedTransactions`. Error codes map in a pure function.
- **Alternatives**: Requiring every app to write a Swift StoreKit 2 bridge (no SDK adapter at all).
- **Depends on**: D1

### D5 - Testing and the sample
- **Question**: How is this verified without store accounts?
- **Decision**: `FakeStore` (configurable products, owned purchases and results) in `:monetization:testing` drives the `Entitlements` tests and the sample's Premium demo. Real adapters are verified as far as reachable without accounts: the Play adapter is exercised on the emulator through a "Check Google Play" action and must report a typed fault; StoreKit is compile-verified, with on-device purchase flows unverified and reported as such.
- **Alternatives**: Shipping without a fake (screens untestable).
- **Depends on**: D1–D4

## Facts

- Play Billing latest is 9.1.0; `QueryProductDetailsResult` carries product details plus unfetched products; `Builder.enableAutoServiceReconnection()` exists - source: billing 9.1.0 classes
- StoreKit 2 is a Swift-only API; StoreKit 1's Objective-C classes are available to Kotlin/Native
- Client-side entitlements can be tampered with on compromised devices; server-side validation needs a backend (out of scope by AGENTS rule)

## Out of scope

- Receipt/purchase-token validation on a server, subscription status webhooks
- Consumables (one-time products are treated as non-consumable entitlements)
- Promotional offers, upgrades and downgrades

## Deferred

- A Swift StoreKit 2 bridge - settle before: StoreKit 1 is removed or an app needs StoreKit 2-only features
