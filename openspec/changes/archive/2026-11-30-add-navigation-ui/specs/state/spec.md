# Spec Delta

## Purpose

Shared application state for bksd consumers: the key set every screen and module reads and writes, its persistence across restarts, and screen-state production without a UI.

## ADDED Requirements

### Requirement: Restoration can be awaited
Apps SHALL be able to suspend until the shared keys hold their persisted values, so the first screen they show reflects restored state.

#### Scenario: Restored before the first screen
- **WHEN** a logged-in session was persisted and the app awaits restoration on a fresh store
- **THEN** the session key reads the persisted session as soon as the wait returns
