# Spec Delta

## Purpose

Shared application state for bksd consumers: the key set every screen and module reads and writes, its persistence across restarts, and screen-state production without a UI.

## ADDED Requirements

### Requirement: Clearing a persisted value persists
Clearing the pending deep link or the locale override SHALL persist like any other write, so a cleared value stays cleared after restart.

#### Scenario: Cleared pending link stays cleared
- **WHEN** a pending deep link is stored, then cleared, and the app restarts
- **THEN** no pending deep link is restored
