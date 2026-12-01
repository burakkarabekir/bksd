# Decisions: overlay-scaffold

Change 3 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

`Screen` stops stacking the top bar above the content. Content now fills the whole screen and draws under the bars, and receives the padding that keeps it clear of them, so a list can scroll under a translucent bar. `Screen` gains a bottom bar slot, hands its bars the content behind them as their glass backdrop, and takes over system-bar insets where there is no bar. A new `BarScrollState` turns the scrolling of a screen's content into a 0..1 collapse fraction that bars read.

## Decisions

### D1 - Content receives padding
- **Question**: How does content avoid the bars while still being able to draw under them?
- **Decision**: `content: @Composable (PaddingValues) -> Unit`, the Compose scaffold convention. Lists pass it as content padding; plain content applies it as a modifier. BREAKING: every `Screen` call site names the parameter.
- **Alternatives**: Keeping the `Column` and adding a separate overlay scaffold (two scaffolds for one job); a composition local only (easy to forget, and invisible at the call site).
- **Depends on**: -

### D2 - Padding value
- **Question**: What is the padding on each edge?
- **Decision**: With a bar: the bar's measured height (the bar itself pads for the system bar it covers). Without a bar: the safe-drawing inset, or the enclosing screen's padding when nested. The value is also published as `LocalScreenPadding`.
- **Alternatives**: Bars only, leaving insets to every app (the sample already drew under the status bar because of that).
- **Depends on**: D1

### D3 - Nesting
- **Question**: The tab bar belongs to the app shell and screens live inside the navigation host. How does a screen learn the tab bar's height?
- **Decision**: The shell uses `Screen(bottomBar = …)`; a `Screen` inside it reads the outer padding from `LocalScreenPadding`, keeps it for edges where it has no bar, and offsets its own bars by it.
- **Alternatives**: A separate shell scaffold type (same layout logic twice); passing the padding through navigation entries (leaks layout into routing).
- **Depends on**: D2

### D4 - Backdrop for bars
- **Question**: How do glass bars find the content behind them?
- **Decision**: `Screen` creates a glass backdrop state, marks its content with it and provides it to the bar slots as `LocalGlassBackdrop`. `GlassSurface` picks it up by default.
- **Alternatives**: Each app wiring a backdrop by hand for every screen.
- **Depends on**: glass-material D2

### D5 - Scroll state for bars
- **Question**: How do bars react to scrolling?
- **Decision**: `BarScrollState` (from `rememberBarScrollState(collapseDistance = 64dp)`), attached with `Modifier.barScroll(state)`. It counts only scroll the content consumed: scrolling down raises `collapsedFraction` to 1 over the distance, scrolling up lowers it, `expand()` resets it. Content that cannot scroll never collapses a bar.
- **Alternatives**: Reading a `LazyListState` (ties bars to one list type and one list); counting raw drag (collapses bars over content that does not move).
- **Depends on**: -

## Facts

- The sample's top bar drew under the status bar; insets were applied by the sample shell only - source: AGENTS.md, `ShellRoot.kt`
- Measuring bars before composing content needs `SubcomposeLayout` - source: Compose layout model

## Out of scope

- Glass and collapsing in `TopBar` (change 5), the new `TabBar` (change 4)
- A top-anchored expand mode for the scroll state (added with the top bar if it needs one)
