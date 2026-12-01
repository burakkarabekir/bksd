# Proposal

## Why

0.2.0 shipped with unchecked items and one visible sample quirk, and Burak asked for an assessment of the Compose Styles API before the next milestone.

## What Changes

- Sample: the tab bar is hidden on the component catalog (D1)
- AGENTS.md records the checks done, the open ones (D2) and the Styles decision (D3)
- `version=0.2.2`; CHANGELOG `0.2.2`; README version

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: public signatures carry no experimental upstream API (D3). ADDED.

## Impact

- Code: `sample/composeApp` (`ShellRoot`), `gradle.properties`, README.md, CHANGELOG.md, AGENTS.md
- No ABI change
