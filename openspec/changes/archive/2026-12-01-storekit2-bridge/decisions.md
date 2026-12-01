# Decisions: storekit2-bridge

Part of 0.4.0, which Burak asked for on 2026-12-01 ("go on with 0.4.0"). Asked how iOS purchases should reach StoreKit 2, Burak chose "Swift bridge file": bksd defines the bridge as a Kotlin interface and ships one Swift file that implements it; no new dependency or module; StoreKit 1 stays as the fallback. The remaining details were decided by Claude under the standing mandate.

## Summary

iOS apps can sell through StoreKit 2. bksd defines `StoreKit2Bridge` and ships `monetization/swift/BksdStoreKit2Bridge.swift`; the app adds that file to its Xcode target and creates its store with `appStore(bridge)`. The rest of the app keeps using `Store` and `Entitlements` unchanged. `appStore()` without a bridge stays on StoreKit 1.

## Decisions

### D1 - Shape of the bridge
- **Question**: What crosses the Kotlin/Swift boundary?
- **Decision**: A Kotlin interface with three callback functions (`products`, `purchase`, `ownedPurchases`) that report bksd's own `Product` and `Purchase`, or a `StoreKit2Error(kind, message)`. Callbacks, not `suspend`, so a Swift class can implement it as an ordinary protocol. `StoreKit2ErrorKind` has `NotAvailable`, `Cancelled`, `ProductNotFound`, `Network`, `Unknown`.
- **Alternatives**: Suspend functions in the interface (Swift cannot implement those as `async`); a separate set of bridge data types (duplicates `Product` and `Purchase`).
- **Depends on**: -

### D2 - The Kotlin side
- **Question**: What does bksd do with the bridge?
- **Decision**: `StoreKit2Store` adapts it to `Store`: maps error kinds to `StoreFault`, reports the first requested id the store left out as `ProductNotFound`, serializes purchases, and treats a callback with neither purchase nor error as `Unknown`. It is tested on the iOS target against a fake bridge.
- **Depends on**: D1

### D3 - The Swift file
- **Question**: What does the shipped implementation do, and how is it distributed?
- **Decision**: Source in the repository at `monetization/swift/BksdStoreKit2Bridge.swift`, copied into the app's target. It loads products with `Product.products(for:)`, purchases with `product.purchase()`, reports only verified transactions and finishes them, lists `Transaction.currentEntitlements`, and finishes transactions arriving through `Transaction.updates`. The transaction token is the original transaction id. It needs iOS 15. The `import` and the type aliases at the top name the app's Kotlin framework and are the only lines an app edits.
- **Alternatives**: A Swift package (chosen against by Burak); compiling Swift inside the Kotlin module (not possible without a package).
- **Depends on**: D1

### D4 - Sample
- **Question**: Does the sample use it?
- **Decision**: Yes. `MainViewController(bridge)` takes the bridge, and the iOS app passes `BksdStoreKit2Bridge()`. The sample keeps an identical copy of the Swift file in its target; the two copies must stay the same.
- **Depends on**: D3

## Facts

- In a framework that does not export `:monetization`, the Swift names carry a module prefix (`MonetizationStoreKit2Bridge`, `MonetizationProduct`); enum entries are lowercased (`.productnotfound`) - source: the generated `SampleComposeApp.h`
- The iOS sample builds with the bridge and launches on the simulator - source: `xcodebuild` on 2026-12-01
- No purchase was made: the simulator has no StoreKit configuration or sandbox account - source: not attempted

## Out of scope

- Server-side validation, offer codes, refunds, subscription status and renewal info
- Removing the StoreKit 1 adapter
