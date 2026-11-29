# Decisions: add-store-secure

Confirmed with Burak on 2026-11-29.

## Summary

`:store:secure` ships a common `SecureStorage` interface (suspend get/put/remove over String secrets, `Outcome` with a sealed `SecureStoreFault`) with named-store factories mirroring `preferencesStore`. Android encrypts with an AndroidKeyStore AES-GCM key and keeps ciphertext in a private SharedPreferences file; iOS uses the Keychain with AfterFirstUnlockThisDeviceOnly. Host tests run over an internal crypto seam; a `:store:secure:testing` module publishes an in-memory fake.

## Decisions

### D1 - Scope and use case
- **Question**: What does this change cover and which sample flow needs it?
- **Decision**: The secure key-value store only. The sample's fake-auth login (M4) stores its session token here; the plan ships the module in M1 so `:state` can build on it.
- **Alternatives**: Deferring the module to M4.
- **Depends on**: -

### D2 - API shape and value type
- **Question**: What is the public shape, and what value type do secrets have?
- **Decision**: A `SecureStorage` interface in commonMain with `suspend fun get(key: String): Outcome<String?, SecureStoreFault>`, `put(key, value): EmptyOutcome<SecureStoreFault>` and `remove(key): EmptyOutcome<SecureStoreFault>`. String values only in 0.1.
- **Alternatives**: A public expect/actual class; a parallel ByteArray API.
- **Why**: Interface + factory is the project's platform-declaration rule and is trivially fakeable; bytes can arrive later without breaking.
- **Depends on**: D1

### D3 - Missing-key semantics
- **Question**: Is reading or removing an absent key an error?
- **Decision**: No. `get` of an absent key is `Success(null)`; `remove` of an absent key succeeds (idempotent).
- **Alternatives**: A NotFound fault.
- **Why**: Project rule: a read of missing data is not an error.
- **Depends on**: D2

### D4 - Fault model and corruption
- **Question**: How do failures surface and what happens to a corrupted entry?
- **Decision**: `SecureStoreFault` sealed interface implementing `Fault`: `Unavailable`, `Corrupted`, `Unknown(code)`. A corrupted or key-invalidated entry is reported as `Corrupted` once and removed, so the next read is `Success(null)`.
- **Alternatives**: Nullable returns with exceptions; keeping corrupted bytes in place.
- **Why**: Errors-as-values rule; report-then-reset follows the error-handling skill for corrupted persisted data.
- **Depends on**: D2

### D5 - Named stores and factories
- **Question**: One namespace or named stores, and which factory signatures?
- **Decision**: Named stores: `secureStorage(context, name, dispatcherProvider)` on Android, `secureStorage(name, dispatcherProvider)` on iOS, with `DispatcherProvider = DispatcherProvider()` defaults; work runs on the provider's io dispatcher. The name namespaces the Keychain service / Android file and key alias.
- **Alternatives**: A single implicit per-app store.
- **Why**: Mirrors `preferencesStore`; independent consumers don't share a key space.
- **Depends on**: D2

### D6 - Android storage
- **Question**: Where does ciphertext live and how is it protected?
- **Decision**: One AES-GCM key per store in AndroidKeyStore; ciphertext (IV + payload, Base64) in a private SharedPreferences file named after the store.
- **Alternatives**: A hand-managed file; the deprecated androidx security-crypto.
- **Depends on**: D5

### D7 - iOS storage
- **Question**: Which Keychain class and accessibility?
- **Decision**: `kSecClassGenericPassword`, service derived from the store name under the `com.bksd` prefix, `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`.
- **Alternatives**: WhenUnlocked (breaks background work); synchronizable iCloud items.
- **Depends on**: D5

### D8 - Android testing strategy
- **Question**: AndroidKeyStore does not exist on the host JVM; how is the Android implementation tested?
- **Decision**: Seam now, Robolectric later: an internal cipher seam lets host tests cover all storage logic with a fake cipher; the thin Keystore adapter is verified on a real device before 0.1. Robolectric is revisited in a separate change only if the device pass finds gaps.
- **Alternatives**: Robolectric now (partial Keystore emulation, JUnit4 runner friction in KMP host tests, new dependency); device tests in the gates.
- **Depends on**: D6

### D9 - Testing artifact
- **Question**: Does a fake ship for consumers?
- **Decision**: Yes: new module `:store:secure:testing` publishing `bksd-store-secure-testing` with an in-memory `FakeSecureStorage` supporting a configurable next-call failure.
- **Alternatives**: Local fakes only.
- **Why**: The sample's fake-auth flow and `:state` tests store a session token.
- **Depends on**: D2

### D10 - Compatibility
- **Question**: Does any published signature change or disappear?
- **Decision**: No. Purely additive; `bksd-store-secure` and `bksd-store-secure-testing` are new artifacts. No dependencies beyond platform APIs and `:foundation`.
- **Alternatives**: -
- **Depends on**: -

## Facts

- Secrets never go through StateStore; the refresh token example routes to `:store:secure` - source: `.claude/skills/bksd-state/SKILL.md`
- Corrupted persisted data is reported as a typed error and the module's design says whether it is reset - source: `.claude/skills/bksd-error-handling/SKILL.md`
- The plan ships store-secure in M1 and describes it as a small API over Keystore and Keychain, depending only on foundation - source: `docs/plan.md` sections 4 and 11
- Robolectric's AndroidKeyStore emulation is partial (no TEE/StrongBox semantics, key-invalidation paths absent), and its JUnit4 runner does not mesh with kotlin.test commonTest classes under the AGP KMP-library host tests - source: Robolectric documented limitations; assessed in this interview
- The gates run host and iOS-simulator tests, not Android device tests - source: `AGENTS.md` Commands

## Out of scope

- ByteArray values
- Biometric- or user-auth-bound keys
- iCloud Keychain sync (items are ThisDeviceOnly)
- Migrations between stores or from other storage
- Robolectric (revisited separately only if needed)

## Deferred

- Real-device verification of the Android Keystore adapter and the iOS Keychain adapter (the simulator test executable has no app identity, so the Keychain reports errSecNotAvailable there; found during apply) - settle before: tagging 0.1
- Robolectric adoption if the device pass finds gaps - settle before: a dedicated follow-up change
