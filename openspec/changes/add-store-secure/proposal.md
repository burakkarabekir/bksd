# Proposal

## Why

Secrets must never travel through StateStore or plain preferences, and the sample's fake-auth login (M4) needs somewhere to keep its session token. The plan ships `:store:secure` in M1 so `:state` can build on a complete storage layer; nothing in the repo can store a secret today.

## What Changes

- New module `:store:secure`, published as `com.bksd:bksd-store-secure`:
  - `SecureStorage` interface in commonMain: suspend `get`/`put`/`remove` over String secrets returning `Outcome` with a sealed `SecureStoreFault` (`Unavailable`, `Corrupted`, `Unknown`) (D2, D4)
  - missing keys read as `Success(null)`; removes are idempotent (D3)
  - named-store factories mirroring `preferencesStore` — Android takes a `Context`, iOS only a name — with an injected `DispatcherProvider` (D5)
  - Android: AndroidKeyStore AES-GCM key per store, ciphertext in a private SharedPreferences file; iOS: Keychain generic password, AfterFirstUnlockThisDeviceOnly (D6, D7)
  - a corrupted or key-invalidated entry is reported once as `Corrupted`, then removed (D4)
- New module `:store:secure:testing`, published as `com.bksd:bksd-store-secure-testing`: in-memory `FakeSecureStorage` with a configurable next-call failure (D9)
- Host tests run the full storage logic over an internal crypto seam; the real Keystore adapter is device-verified before 0.1 (D8, deferred)
- `:bom` gains both constraints; no new third-party dependencies (D10)

No **BREAKING** changes: both artifacts are new (D10).

## Capabilities

### Modified Capabilities
- `store`: adds secure key-value storage requirements (secret round trip, missing-key and fault semantics, platform protection guarantees, published fake) alongside the existing preferences requirements. No existing requirement changes — all deltas are ADDED.

### New Capabilities

None — `store` already exists.

## Impact

- Code: new `store/secure/` and `store/secure/testing/` modules, `settings.gradle.kts`, `bom/build.gradle.kts`, AGENTS.md current state and module list
- Published artifacts: `bksd-store-secure`, `bksd-store-secure-testing` (both new), `bksd-bom` (two constraints)
- Dependencies: `:foundation` (api) only; platform Keystore/Keychain APIs need no artifacts
- Consumers: the sample's auth flow (M4) and `:state` tests (M1) via the fake
