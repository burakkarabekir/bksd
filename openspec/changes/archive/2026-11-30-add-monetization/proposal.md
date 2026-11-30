# Proposal

## Why

M5's last core module. Paid features need products, purchases and restore on both stores, and the app needs one answer to "is premium active?". Each store has its own SDK shape, error codes and acknowledgement rules.

## What Changes

- New module `:monetization`, published as `com.bksd:bksd-monetization`: `Store`, `Product`, `ProductType`, `Purchase`, `PurchaseState`, `StoreFault` (D1); `Entitlements` (D2); Android `playStore(context, currentActivity)` on Play Billing 9.1.0 (D3); iOS `appStore()` on StoreKit 1 (D4)
- New `:monetization:testing`, published as `com.bksd:bksd-monetization-testing`: `FakeStore` (D5)
- Catalog: `com.android.billingclient:billing` 9.1.0
- Sample: Settings → Premium (demo store: products, buy, restore, entitlement badge) and "Check Google Play" (real adapter, typed fault without an account)

## Capabilities

### New Capabilities
- `monetization`: listing products, purchasing, restoring, and deriving entitlements across stores.

### Modified Capabilities
None.

## Impact

- Code: new `monetization/`, `monetization/testing/`, settings, `:bom`, catalog, sample, AGENTS.md
- Published artifacts: `bksd-monetization`, `bksd-monetization-testing` (new), `bksd-bom`
- Dependencies: Play Billing 9.1.0 (Android implementation); StoreKit (iOS system framework)
