# Proposal

## Why

Lint was advisory, so older modules had drifted out of format, and there was no API reference beyond the README.

## What Changes

- `ktlintCheck` and `detekt` are gates; the repository is formatted to pass (D2, D3)
- Dokka 2.3.0 through the publish convention; `dokkaGenerate` builds a local site (D4)
- `version=0.5.0` (D5)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: lint gates and a local API reference. ADDED.

## Impact

- Code: formatting in `:foundation`, `:network`, `:store:prefs`, `:store:secure`, their testing modules, the sample and the root script; `build-logic` publish convention; version catalog; README.md, CHANGELOG.md, AGENTS.md, `gradle.properties`
- New build-only dependency: Dokka. No ABI change.
