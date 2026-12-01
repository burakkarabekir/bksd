# Proposal

## Why

bksd's loading indicator is the same arc on both platforms; on iOS users expect the system spinner.

## What Changes

- `LoadingIndicatorStyle`, `LocalLoadingIndicatorStyle`, public `LoadingIndicator` (D2, D3)
- An iOS-style drawn spinner; `LoadingView`, loading `Button` and pull-to-refresh use the provided style (D1, D4)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `components`: Loading indicator (ADDED).

## Impact

- Code: `:components` (new `androidMain` / `iosMain` source sets for one constant)
- ABI dump of `:components`: additive
