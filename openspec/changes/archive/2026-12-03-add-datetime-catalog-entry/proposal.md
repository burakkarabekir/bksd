# Proposal

## Why

The water app (`../mono-water-app`, change `add-logging`) needs a date library and takes its version catalog from bksd, so the entry has to live here.

## What Changes

- `gradle/libs.versions.toml`: version `kotlinx-datetime = "0.8.0"` and library `kotlinx-datetime`.
- AGENTS.md tech-stack note.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. No SDK behaviour changes; `skip_specs` is set.

## Impact

- The catalog only. No module depends on the new entry; no ABI, version or BOM change.
