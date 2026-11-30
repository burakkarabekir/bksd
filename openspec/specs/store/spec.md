# store Specification

## Purpose

Local storage for bksd consumers: creating and sharing platform-correct preference stores, secure storage, and database setup.

## Requirements

### Requirement: Preferences store creation
The store module SHALL create a preferences store from an explicit file path in common code, and SHALL offer platform conveniences — Android taking a context and a name, iOS taking only a name — that place the file in the platform's standard app-data location.

#### Scenario: Common factory on an explicit path
- **WHEN** common code creates a preferences store for an explicit file path
- **THEN** a working store backed by exactly that file is returned

#### Scenario: Android default location
- **WHEN** an Android consumer creates a store named "settings" with a context
- **THEN** the file is `<filesDir>/datastore/settings.preferences_pb`

#### Scenario: iOS default location
- **WHEN** an iOS consumer creates a store named "settings"
- **THEN** the file is `Library/Application Support/datastore/settings.preferences_pb` inside the app container

### Requirement: One store instance per file
The factory SHALL return the same store instance for the same resolved path, so two active stores can never point at one file. The first creation wins: later calls for that path return the cached instance regardless of their arguments.

#### Scenario: Repeated creation returns the cached instance
- **WHEN** the factory is called twice with the same path
- **THEN** both calls return the same instance

#### Scenario: Different paths get different instances
- **WHEN** the factory is called with two different paths
- **THEN** two independent stores are returned

### Requirement: Injectable store dispatching
Store creation SHALL accept a dispatcher provider, defaulting to the platform provider, and run the store's work on its io dispatcher. A test-controlled provider therefore controls when reads and writes execute.

#### Scenario: Test provider controls store work
- **WHEN** a store is created with a provider backed by a test dispatcher and a read is started
- **THEN** the read completes only once the test dispatcher runs its queued work

### Requirement: Fresh store serves defaults
A store whose file does not exist yet SHALL behave as empty: reading any key yields no value, and the caller's default applies.

#### Scenario: Reading from a fresh store
- **WHEN** a key is read from a store created on a path with no file
- **THEN** the key is absent and the consumer's default is used

### Requirement: Preferences survive re-creation
A value written through a store SHALL be readable from a store created later on the same path, across process restarts.

#### Scenario: Round trip across store instances
- **WHEN** a value is written, the store is released, and a new store is created on the same path
- **THEN** reading the key yields the written value

### Requirement: Corruption resets to empty
When the file on disk cannot be read as preferences, the store SHALL replace it with empty preferences instead of failing reads: every key falls back to its default and later writes work normally.

#### Scenario: Corrupted file is replaced
- **WHEN** the file contains bytes that are not valid preferences and the store is read
- **THEN** the read yields empty preferences and no error reaches the consumer

#### Scenario: Writes work after a reset
- **WHEN** a value is written after a corruption reset
- **THEN** the value is stored and readable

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

### Requirement: Typed store creation
The store module SHALL create a typed store from an explicit file path and a value serializer that defines the default value. Typed stores share the preference stores' guarantees: one cached instance per resolved path, work on an injectable dispatcher provider's io dispatcher.

#### Scenario: Typed round trip
- **WHEN** a typed value is written through a typed store and read back
- **THEN** the read yields the written value

#### Scenario: One typed instance per path
- **WHEN** a typed store is created twice for the same path
- **THEN** both calls return the same instance

### Requirement: Typed store corruption resets to the serializer default
When a typed store's file cannot be read with its serializer, the store SHALL replace the content with the serializer's default value instead of failing reads.

#### Scenario: Corrupted typed file is replaced
- **WHEN** the file contains bytes the serializer cannot read and the store is read
- **THEN** the read yields the serializer's default value and no error reaches the consumer

### Requirement: Database builder creation
The store:db module SHALL create a Room database builder for a database class from an absolute file path in common code, and from a database name on each platform resolving to the platform's standard database location. The builder is Room's own, so consumers add migrations and callbacks before building.

#### Scenario: Built database round-trips rows
- **WHEN** a consumer builds a database from the builder, inserts a row, closes it and builds again on the same path
- **THEN** the row is read back

### Requirement: Uniform driver and injectable dispatch
Builders SHALL use the bundled SQLite driver on every platform and run queries on the io dispatcher of an injectable dispatcher provider.

#### Scenario: Queries run on the injected dispatcher
- **WHEN** a builder is created with a dispatcher provider and the built database runs a query
- **THEN** the query executes on that provider's io dispatcher

### Requirement: No silent data loss on schema change
Builders SHALL NOT enable destructive migration fallback. Opening a database whose stored schema version has no migration path fails with an error instead of deleting data, unless the consumer explicitly enabled destructive fallback on the builder.

#### Scenario: Missing migration fails loudly
- **WHEN** a database file at version 1 is opened by a version 2 database with no migration
- **THEN** opening fails and the version 1 rows remain on disk
