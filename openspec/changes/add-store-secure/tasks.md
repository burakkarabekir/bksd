# Tasks

## 1. Module scaffold and contract

- [ ] 1.1 Create `store/secure/build.gradle.kts` (kmp.library, publish, ktlint, detekt, kover; `api(projects.foundation)`) and register `:store:secure` in `settings.gradle.kts` with its `:bom` constraint
- [ ] 1.2 Add `SecureStorage` and `SecureStoreFault` in commonMain per the design signatures; verify `./gradlew :store:secure:publishToMavenLocal` produces `com.bksd:bksd-store-secure`
- [ ] 1.3 Run `updateLegacyAbi` and commit the new dumps with the code

## 2. Common engine

- [ ] 2.1 Implement the internal seams (`ValueCipher`, `CipherTextStore`) and `CipherSecureStorage`: Base64 framing, fault mapping, corrupted-entry removal, work on the provider's io dispatcher
- [ ] 2.2 Write commonTests with fake seams covering: round trip, overwrite, absent-key get/remove/remove-then-read, corruption reported once then entry removed, cipher exceptions mapped to Unavailable/Corrupted/Unknown, and a TestDispatcherProvider-gated operation; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [ ] 2.3 Run `updateLegacyAbi` and commit the updated dumps with the code

## 3. Android implementation

- [ ] 3.1 Implement the Keystore `ValueCipher` (AES-GCM key per store, alias `bksd.secure.<name>`, IV-prefixed payload, exception mapping per design) and the SharedPreferences `CipherTextStore` (file `bksd.secure.<name>`, synchronous commit)
- [ ] 3.2 Implement the Android `secureStorage(context, name, dispatcherProvider)` factory wiring the seams, with name-derivation (alias and file name) in internal functions
- [ ] 3.3 Write androidHostTests for the name derivation and for the SharedPreferences `CipherTextStore` over a fake SharedPreferences; verify `testAndroidHostTest` passes
- [ ] 3.4 Run `updateLegacyAbi` and commit the updated dumps with the code

## 4. iOS implementation

- [ ] 4.1 Implement `KeychainSecureStorage` over SecItem APIs (generic password, service `com.bksd.<name>`, AfterFirstUnlockThisDeviceOnly, status mapping per design) and the iOS `secureStorage(name, dispatcherProvider)` factory
- [ ] 4.2 Write iosTests: round trip, overwrite, absent key, remove-then-read, independence of two named stores, and the item's presence under the expected service; verify `iosSimulatorArm64Test` passes
- [ ] 4.3 Run `updateLegacyAbi` and commit the updated dumps with the code

## 5. Testing artifact

- [ ] 5.1 Create the `:store:secure:testing` module (kmp.library, publish, ktlint, detekt, kover; `api(projects.store.secure)`), register it in `settings.gradle.kts`, add the `:bom` constraint; verify `./gradlew :store:secure:testing:publishToMavenLocal` produces `com.bksd:bksd-store-secure-testing`
- [ ] 5.2 Implement `FakeSecureStorage` per the design (full contract, `failNextWith` affecting exactly one operation, `stored` view)
- [ ] 5.3 Write commonTests: fake honors round-trip/missing-key/remove semantics and fails exactly the next operation with the configured fault; verify both test gates pass
- [ ] 5.4 Run `updateLegacyAbi` for the new module and commit its dumps

## 6. Documentation and integration

- [ ] 6.1 Update AGENTS.md: module list gains `:store:secure` and `:store:secure:testing`, "Current state" records the module and the deferred device verification
- [ ] 6.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-store-secure`); archiving is part of done.
- Before 0.1: verify the Android Keystore adapter on a real device (deferred item from decisions.md).
