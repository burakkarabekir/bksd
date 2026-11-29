# Spec Delta

## ADDED Requirements

### Requirement: Secure store creation
The store module SHALL create named secure stores — Android taking a context and a name, iOS taking only a name — where the name defines an independent key space. Store operations SHALL run on the io dispatcher of an injectable dispatcher provider, defaulting to the platform provider.

#### Scenario: Named stores are independent
- **WHEN** two secure stores are created with different names and the same key is written in one
- **THEN** reading that key from the other store yields no value

#### Scenario: Test provider controls secure-store work
- **WHEN** a secure store is created with a provider backed by a test dispatcher and an operation is started
- **THEN** the operation completes only once the test dispatcher runs its queued work

### Requirement: Secret round trip
A secure store SHALL store a string secret under a key and return exactly that secret on later reads, replacing any previous value for the key.

#### Scenario: Put then get
- **WHEN** a secret is put under a key and the key is read
- **THEN** the read succeeds with exactly the stored secret

#### Scenario: Overwrite
- **WHEN** a second secret is put under the same key
- **THEN** a later read yields the second secret

### Requirement: Missing keys are not errors
Reading a key that was never written or was removed SHALL succeed with no value, and removing an absent key SHALL succeed.

#### Scenario: Reading an absent key
- **WHEN** a key that was never written is read
- **THEN** the operation succeeds and carries no value

#### Scenario: Removing an absent key
- **WHEN** a key that was never written is removed
- **THEN** the operation succeeds

#### Scenario: Remove then read
- **WHEN** a stored key is removed and then read
- **THEN** the read succeeds and carries no value

### Requirement: Secrets are protected at rest
A secret SHALL NOT be recoverable from the store's persisted data alone. On Android the value is encrypted with a key held by the platform key store, so the backing file contains no plaintext; on iOS the value lives in the system Keychain, readable after the first unlock and never included in off-device backups.

#### Scenario: Android backing file holds no plaintext
- **WHEN** a secret is stored on Android and the backing file's contents are inspected
- **THEN** the secret's plaintext does not appear in the file

#### Scenario: iOS secret lives in the Keychain
- **WHEN** a secret is stored on iOS
- **THEN** it is retrievable through the store and resides in the system Keychain under the store's service

### Requirement: Secure store faults are typed
Secure store operations SHALL report failures as typed values: an unavailable or locked platform key facility, corrupted or no-longer-decryptable data, and otherwise-unmapped platform errors carrying their platform code. Faults implement the shared root error interface.

#### Scenario: Unexpected platform error
- **WHEN** the platform storage fails with an error the store does not specifically map
- **THEN** the operation fails with the unknown fault carrying the platform's error code

### Requirement: Corrupted secrets reset
When a stored entry can no longer be decrypted or parsed, the read SHALL fail once with the corruption fault and remove the entry, so the next read succeeds with no value.

#### Scenario: Corrupted entry is reported then removed
- **WHEN** an entry's persisted data is corrupted and the key is read twice
- **THEN** the first read fails with the corruption fault and the second read succeeds with no value

### Requirement: Published secure-store fake
The store module SHALL publish a testing artifact with an in-memory secure store that honors the full contract and can be told to fail its next operation with a given fault.

#### Scenario: Fake honors the contract
- **WHEN** a secret is put, read, and removed on the fake
- **THEN** the results match a real store's missing-key, round-trip and remove semantics

#### Scenario: Fake fails on demand
- **WHEN** the fake is configured to fail the next operation with a fault and an operation runs
- **THEN** that operation fails with exactly that fault and later operations succeed again
