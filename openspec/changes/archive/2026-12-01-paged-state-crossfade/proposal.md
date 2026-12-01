# Proposal

## Why

`PagedColumn` cut between its full-screen states while every other state change in the kit animates since 0.2.0.

## What Changes

- `PagedColumn` fades between loading, failed, empty and content (D1), immediately when the change comes right after the list appears (D2)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `paging-ui`: phase changes fade. ADDED.

## Impact

- Code: `:paging-ui` (`PagedContent`, new `PagedPhase`)
- No public API or ABI change
