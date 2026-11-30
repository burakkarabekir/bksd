# Proposal

## Why

M6 closes 0.1: a release version, a BOM that covers everything, proof that an outside project can consume the SDKs through it, and documentation an adopter can follow.

## What Changes

- `version=0.1.0` (D1)
- `checkBomCoverage` verification task in the root build: fails when a published module is not constrained by the BOM (D1)
- Consumer proof in a scratch project (not committed) (D2)
- README rewritten as the user guide; new CHANGELOG.md (D3)
- AGENTS.md current state; plan open item 1 stays open (remote publishing) (D4)
- Local tag `v0.1.0` (D4)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: adds BOM coverage verification. All deltas are ADDED.

## Impact

- Code: `gradle.properties`, root `build.gradle.kts`, README.md, CHANGELOG.md, AGENTS.md
- Published artifacts: every module at 0.1.0 (Maven local)
