# Spec Delta

## Purpose

Shared application state for bksd consumers: the key set every screen and module reads and writes, its persistence across restarts, and screen-state production without a UI.

## ADDED Requirements

### Requirement: Restoration never overwrites persisted state
Restoring shared state SHALL NOT write to storage, and no value captured before restoration completed may be persisted afterwards, so a restart can never replace a persisted value with a default.

#### Scenario: Restart keeps persisted values on disk
- **WHEN** a store is wired to a file holding non-default values and restoration completes
- **THEN** the file still holds exactly those values

### Requirement: Values set before restoration win
A value written to a shared key before restoration completes SHALL be kept in memory and persisted, rather than replaced by the older persisted value.

#### Scenario: Early write survives restore
- **WHEN** the theme is set in memory immediately after wiring, before the persisted theme is restored
- **THEN** the theme keeps the new value and the file ends up holding it
