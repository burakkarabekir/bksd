# Proposal

## Why

Push was only a payload helper: apps had to keep the token and wire messages to notifications themselves, and nothing verified secure storage on real devices.

## What Changes

- `PushMessaging`, `PushRegistration` in `:notifications`; `registerWithApns()` and `onApnsToken()` on iOS (D1, D2)
- README: the Android forwarding snippet and the iOS app-delegate snippet (D2, D3)
- Sample: Diagnostics screen with push registration, simulated push and secure-storage check; iOS app delegate (D4)
- `version=0.4.0` (D5)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `notifications`: push registration and incoming messages. ADDED.

## Impact

- Code: `:notifications` common and iOS sources and tests, sample (new Diagnostics screens, dependencies, iOS `AppDelegate.swift`), README.md, CHANGELOG.md, AGENTS.md, `gradle.properties`
- ABI: additive
- No new dependency
