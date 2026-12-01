# Proposal

## Why

Floating glass bars need content to scroll underneath them. `Screen` stacks its top bar above the content, and the tab bar sits outside any scaffold, so nothing can draw under a bar.

## What Changes

- `Screen`: content draws under bars and receives `PaddingValues`; new `bottomBar` slot; system-bar insets where there is no bar; nested screens inherit padding (D1–D3) — **BREAKING**: `content` takes `PaddingValues`
- `LocalScreenPadding` (D2); bars get the content as `LocalGlassBackdrop` (D4)
- `BarScrollState`, `rememberBarScrollState`, `Modifier.barScroll` (D5)
- The sample shell hosts its tab bar in `Screen(bottomBar)`; screens apply the padding

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `components`: the scaffold part of Containers moves to its own requirement (MODIFIED Containers, ADDED Screen scaffold, ADDED Bar scroll state).

## Impact

- Code: `:components`, every sample screen
- ABI dump of `:components` changes (BREAKING)
