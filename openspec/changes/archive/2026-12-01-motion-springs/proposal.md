# Proposal

## Why

bksd animations can only be timed tweens. Current iOS and Android UIs move on springs and respect the reduced-motion setting; the token contract has neither.

## What Changes

- `MotionSpring` and six spring tokens in `MotionTokens` (D1, D2), with baseline values (D3) — **BREAKING**: `MotionTokens`' constructor gains six parameters
- `ProvideTheme` gains `reduceMotion`; `Tokens.reduceMotion` (D4) — **BREAKING**: `ProvideTheme`'s signature changes
- `systemReduceMotion()` for Android and iOS (D5)
- The sample passes the system setting to its theme

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `design-tokens`: the role set gains spring tokens (MODIFIED), reduced motion (ADDED).

## Impact

- Code: `:design-tokens`, the sample's `App.kt`
- ABI dumps of `:design-tokens` change (BREAKING, released as 0.2.0)
- No new dependency
