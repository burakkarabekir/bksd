# Proposal

## Why

The iOS adapter uses StoreKit 1, deprecated since iOS 18. StoreKit 2 is Swift-only, so Kotlin cannot call it directly.

## What Changes

- `StoreKit2Bridge`, `StoreKit2Error`, `StoreKit2ErrorKind` and `appStore(bridge)` in `:monetization` (iOS) (D1, D2)
- `monetization/swift/BksdStoreKit2Bridge.swift`, the shipped implementation (D3)
- The sample's iOS app uses it (D4)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `monetization`: the App Store through StoreKit 2. ADDED.

## Impact

- Code: `:monetization` iOS sources and tests, `monetization/swift`, sample iOS entry point and Xcode target
- ABI: additive, iOS only
