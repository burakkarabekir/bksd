# Proposal

## Why

Screen transitions are fixed-duration tweens, the back gesture replays the pop, and tab switches cut. With spring tokens available, navigation can move the way the rest of the kit now does.

## What Changes

- Push/pop on springs without overshoot; back-gesture preview (D1, D2)
- Entering content fades in on tab and root switches (D3)
- Sheets show and settle on springs (D1)
- `MotionSpring.withoutOvershoot()` becomes public (D1)
- Sheets dismiss on system back and keep their content clear of the tab bar (D5)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `navigation-ui`: Host renders the visible stack (MODIFIED).
- `design-tokens`: Spring without overshoot (ADDED).

## Impact

- Code: `:navigation-ui`, `:design-tokens` (one function made public; ABI additive)
