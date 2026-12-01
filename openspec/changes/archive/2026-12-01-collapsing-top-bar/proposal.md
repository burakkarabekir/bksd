# Proposal

## Why

The top bar is an opaque band under the status bar. With content now able to scroll under bars, it should be glass, reach the top edge, and offer the large collapsing title current platforms use.

## What Changes

- `TopBar`: glass, covers the status bar, `scrollState` and `largeTitle` parameters (D1–D3)
- `Screen` places the top bar at the top edge and paints its background inside the backdrop (D1, D5)
- `BarScrollMode` with `ExpandAtTop`; `rememberBarScrollState(mode, collapseDistance)` is saveable (D4) — **BREAKING**: parameter order of `rememberBarScrollState`
- `GlassSurface(rim)`; blur draws the background color first (D2, D5)
- `PullToRefreshBox(indicatorPadding)`; `PagedColumn` offsets the indicator by its top padding (D6)
- Sample: Products has a collapsing large title and scrolls under both bars; Settings a static large title; the catalog's bar turns glass on scroll

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `components`: Bar scroll state (MODIFIED), Top bar (ADDED).

## Impact

- Code: `:components`, `:paging-ui`, sample screens
- ABI dumps of `:components` change
