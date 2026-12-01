# Proposal

## Why

Every control changes state in a single frame. With spring tokens in place the kit can respond to touch and state the way current platform controls do.

## What Changes

- Button: press scale, animated colors (D1, D2)
- SegmentedControl: sliding selection, animated text color (D2)
- TextField: focused look, animated border/label, error text grows in (D2, D3)
- SnackbarHost: slide and fade in and out (D2)
- Onboarding page indicator: current dot stretches (D2)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `components`: Control motion (ADDED).

## Impact

- Code: `:components` only; no public signature or ABI change
