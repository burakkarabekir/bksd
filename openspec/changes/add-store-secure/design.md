# Design

## Public API

All declarations are additive. No public expect/actual; the platform factories are ordinary androidMain/iosMain functions.

### com.bksd.store.secure — commonMain (module :store:secure)

```kotlin
/**
 * Stores string secrets under keys, protected by the platform's key facility.
 * Operations are one-shot suspend calls running on the store's io dispatcher;
 * cancellation propagates and leaves no partial writes observable per key.
 * Reading or removing an absent key is not an error.
 */
public interface SecureStorage {

    /** The secret for [key], Success(null) when absent, or a [SecureStoreFault]. */
    public suspend fun get(key: String): Outcome<String?, SecureStoreFault>

    /** Stores [value] under [key], replacing any previous value. */
    public suspend fun put(key: String, value: String): EmptyOutcome<SecureStoreFault>

    /** Removes [key]; succeeds when the key is absent. */
    public suspend fun remove(key: String): EmptyOutcome<SecureStoreFault>
}

/** Failures of the platform secure-storage facility. */
public sealed interface SecureStoreFault : Fault {

    /** The platform key facility is unavailable or locked. */
    public data object Unavailable : SecureStoreFault

    /** The stored entry can no longer be decrypted or parsed; it has been removed. */
    public data object Corrupted : SecureStoreFault

    /** An unmapped platform error, carrying the platform's [code] when it has one. */
    public data class Unknown(public val code: Int?) : SecureStoreFault
}
```

### com.bksd.store.secure — androidMain

```kotlin
/**
 * Creates the secure store named [name]: an AES-GCM key in AndroidKeyStore
 * (alias `bksd.secure.<name>`) encrypts each value; ciphertext lives in the
 * private SharedPreferences file `bksd.secure.<name>`. Work runs on
 * [dispatcherProvider]'s io dispatcher.
 */
public fun secureStorage(
    context: Context,
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): SecureStorage
```

### com.bksd.store.secure — iosMain

```kotlin
/**
 * Creates the secure store named [name], backed by Keychain generic-password
 * items under service `com.bksd.<name>` with accessibility
 * AfterFirstUnlockThisDeviceOnly. Work runs on [dispatcherProvider]'s io
 * dispatcher.
 */
public fun secureStorage(
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): SecureStorage
```

### com.bksd.store.secure.testing — commonMain (new module :store:secure:testing)

```kotlin
/**
 * An in-memory [SecureStorage] honoring the full contract. Not thread-safe;
 * intended for single-threaded test bodies.
 */
public class FakeSecureStorage : SecureStorage {

    /** Makes exactly the next operation fail with [fault]; later calls succeed. */
    public fun failNextWith(fault: SecureStoreFault)

    /** The stored secrets, for assertions. */
    public val stored: Map<String, String>

    override suspend fun get(key: String): Outcome<String?, SecureStoreFault>

    override suspend fun put(key: String, value: String): EmptyOutcome<SecureStoreFault>

    override suspend fun remove(key: String): EmptyOutcome<SecureStoreFault>
}
```

## Context

See proposal.md — Why. Built on `:foundation` (Outcome, Fault, DispatcherProvider) and the existing conventions. Constraints: errors as values, no broad catches (specific platform exceptions are mapped), explicit API, committed ABI dumps, gates run host + iOS-simulator tests only (decisions D8).

## Goals / Non-Goals

**Goals:**
- One secure-store contract whose full logic is testable on the host and the iOS simulator
- The Android crypto path isolated behind a seam so only a thin adapter is device-only

**Non-Goals:**
- ByteArray secrets, biometric-bound keys, iCloud sync, migrations (decisions: Out of scope)

## Decisions

- **Common engine over two internal seams.** commonMain holds `internal interface ValueCipher` (encrypt/decrypt bytes, throwing platform exceptions) and `internal interface CipherTextStore` (read/write/remove a Base64 string per key), plus `internal class CipherSecureStorage` implementing `SecureStorage` over them: Base64 framing, fault mapping, corrupted-entry removal, `withContext(io)`. commonTest covers this engine with fake seams on both platforms. Alternative — per-platform storage classes — would duplicate the logic and leave it host-untestable on Android.
- **Android wires the seams**: a Keystore-backed `ValueCipher` (AES-GCM key per store, alias `bksd.secure.<name>`, IV prepended to ciphertext) and a `CipherTextStore` over the private SharedPreferences file `bksd.secure.<name>`. Exception mapping: `KeyPermanentlyInvalidatedException`/`AEADBadTagException` → `Corrupted`; keystore unavailable/locked → `Unavailable`; other platform exceptions → `Unknown(null)`.
- **iOS bypasses the cipher seam**: the Keychain already stores encrypted; `KeychainSecureStorage` implements `SecureStorage` directly over `SecItemCopyMatching/Add/Update/Delete`. Status mapping: `errSecItemNotFound` → Success(null); `errSecInteractionNotAllowed` → `Unavailable`; undecodable payload → `Corrupted` + delete; other statuses → `Unknown(status)`.
- **No instance cache** (unlike `preferencesStore`): secure stores hold no open file resource and duplicate instances are harmless; the name alone namespaces them.
- **Fake failure model**: `failNextWith` affects exactly one operation, matching the spec scenario, so tests can't accidentally leave the fake failing.

## Risks / Trade-offs

- [Keychain calls in iosSimulatorArm64Test may hit entitlement limits in the test process] → generic-password items normally work in simulator test runners; if not, the iosTest narrows to the engine + status mapping and the device pass covers the rest (same deferred item as Android).
- [The real Keystore adapter is not exercised by the gates] → accepted in D8; recorded as a deferred item before 0.1, with Robolectric as the fallback plan.
- [`Unknown(code)` is a public data class] → single-property, closed hierarchy; same reasoning as `Outcome`.
- [SharedPreferences commit latency] → writes use synchronous commit on the io dispatcher; entries are tiny.

## Migration Plan

Additive only: two new artifacts and BOM constraints. Nothing external consumes bksd yet; no rollback concerns.
