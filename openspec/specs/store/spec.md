# store Specification

## Purpose

Local storage for bksd consumers: creating and sharing platform-correct preference stores, and in later changes secure storage and database helpers.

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
