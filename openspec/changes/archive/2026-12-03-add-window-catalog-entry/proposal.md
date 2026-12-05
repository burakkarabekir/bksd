# Proposal

## Why

The water app (`../mono-water-app`, change `add-tabletop-layout`) reads the hinge of a folding phone and takes its version catalog from bksd, so the entry has to live here.

## What Changes

- `gradle/libs.versions.toml`: version `androidx-window = "1.5.1"` and library `androidx-window`.
- AGENTS.md tech-stack note.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. No SDK behaviour changes; `skip_specs` is set.

## Impact

- The catalog only. No module depends on the new entry; no ABI, version or BOM change.
