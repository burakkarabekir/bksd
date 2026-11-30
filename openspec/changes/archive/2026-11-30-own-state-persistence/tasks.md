# Tasks

## 1. Owned persistence

- [x] 1.1 Add `PersistedState`, `PersistedStateSerializer`, `PersistedKey`; move the shared keys to `PersistedKey`
- [x] 1.2 Implement the internal sync and wire `appStateStore`, `appStateDataStore`, `awaitRestored` to `DataStore<PersistedState>`; remove statestore-datastore
- [x] 1.3 Update and add tests per the design; host + iOS pass repeatedly; ABI dumps
- [x] 1.4 Update the sample wiring; verify ≥10 process-death cycles on the emulator without a reset

## 2. Documentation and integration

- [x] 2.1 AGENTS.md State decision and current state
- [x] 2.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
