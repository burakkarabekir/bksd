# state Specification

## Purpose

Shared application state for bksd consumers: the key set every screen and module reads and writes, its persistence across restarts, and screen-state production without a UI.

## Requirements

### Requirement: Shared key set with defaults
The state module SHALL define exactly one key for each shared concern — session, theme mode, locale, onboarding completed, pending deep link — with a default correct for a fresh install: logged out, Auto theme, system locale (no value), onboarding not completed, no pending link.

#### Scenario: Fresh install reads defaults
- **WHEN** a fresh state store reads every shared key
- **THEN** session is logged out, theme mode is Auto, locale is absent, onboarding completed is false and the pending deep link is absent

#### Scenario: Theme mode offers Auto, Light and Dark
- **WHEN** a consumer sets the theme mode
- **THEN** the accepted values are exactly Auto, Light and Dark

### Requirement: Observable state updates
Reading a shared key SHALL yield observable state: after a value is written, every consumer observing that key sees the new value without re-reading.

#### Scenario: Write updates observers
- **WHEN** one consumer observes the theme key and another writes Dark
- **THEN** the observer sees Dark

### Requirement: Shared state persists across restarts
Values written to the shared keys SHALL survive recreation of the store on the same file, each stored under a stable contract name. Before restoration completes, reads observe defaults.

#### Scenario: Theme survives a restart
- **WHEN** theme mode is set to Dark, the store is released, and a new store is wired on the same file
- **THEN** the theme key reads Dark after restoration

#### Scenario: Defaults before restore completes
- **WHEN** a key is read after wiring but before restoration has completed
- **THEN** the key's default is observed

### Requirement: Session restores without secrets
The session key SHALL distinguish logged-out from logged-in-with-user-identity exhaustively, persist only non-secret identity, and restore a logged-in session on relaunch. Secret material never passes through shared state.

#### Scenario: Logged-in session survives relaunch
- **WHEN** the session is set to logged-in with a user id and the store is rewired on the same file
- **THEN** the session reads logged-in with that user id after restoration

#### Scenario: Matching is exhaustive
- **WHEN** a consumer matches on the session value
- **THEN** the compiler requires exactly the logged-out and logged-in cases

### Requirement: Scoped persistence wiring
Wiring the store SHALL take a coroutine scope and a dispatcher provider, host the persistence loop in that scope on the provider's io dispatcher, and stop persisting when the scope is cancelled. (The underlying library hops to its own internal dispatchers for restore and save work; the provider governs only the hosting coroutine.)

#### Scenario: Cancelled scope stops persistence
- **WHEN** a value is persisted, the wiring scope is cancelled, and another value is written afterwards
- **THEN** a store rewired on the same file restores the first value but not the one written after cancellation

### Requirement: Screen state from an injected dispatcher
The state module SHALL produce screen state from a composable computation with the dispatcher supplied by a dispatcher provider, never a hardcoded global dispatcher. The produced state updates when its inputs change.

#### Scenario: Produced state follows its inputs
- **WHEN** screen state is produced from an observable input and the input changes
- **THEN** the produced state updates to the new computation result

#### Scenario: Dispatcher comes from the provider
- **WHEN** screen state is produced with a test dispatcher provider
- **THEN** updates are computed only when the test dispatcher runs

### Requirement: Clearing a persisted value persists
Clearing the pending deep link or the locale override SHALL persist like any other write, so a cleared value stays cleared after restart.

#### Scenario: Cleared pending link stays cleared
- **WHEN** a pending deep link is stored, then cleared, and the app restarts
- **THEN** no pending deep link is restored
