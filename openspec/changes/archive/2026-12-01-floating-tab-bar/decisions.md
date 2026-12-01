# Decisions: floating-tab-bar

Change 4 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01 together with reference screenshots (Instagram, Apple Music, Apple Podcasts). The details were decided by Claude under the standing mandate; no interview was run.

## Summary

The tab bar becomes a floating glass capsule over the content: icon and label per tab, and a darker capsule behind the selected tab that slides to the new tab on a spring. An optional accessory capsule sits above the bar and an optional trailing action is a glass circle beside it. When the content scrolls down, the bar shrinks to a circle showing the selected tab's icon, the accessory moves into the same row and the action shrinks with it — three pieces in one row. Scrolling back up, tapping the circle, changing tab or navigating restores the full bar.

## Decisions

### D1 - navigation-ui depends on components
- **Question**: The tab bar needs the glass surface and the bar scroll state, which live in `:components`. AGENTS.md lists `navigation-ui → navigation, design-tokens` and says to ask before adding a dependency between SDK modules.
- **Decision**: `:navigation-ui` gains `api(projects.components)`. Burak approved a plan in which the tab bar in navigation-ui is built from the glass material; this dependency is what that requires, so it is recorded here and in AGENTS.md instead of being asked again.
- **Alternatives**: Moving glass into `:design-tokens` (puts a rendering library into the token contract); duplicating the glass surface in navigation-ui (two Haze wrappers).
- **Depends on**: glass-material D2, overlay-scaffold D5

### D2 - Items carry an icon
- **Question**: How does an app give each tab an icon when bksd ships no icon set?
- **Decision**: `icon: @Composable (tab: Tab, tint: Color) -> Unit`, the trailing lambda. The bar passes the animated tint (accent when selected, onSurfaceVariant otherwise). `label` stays and names the tab under the icon and for accessibility. BREAKING: `icon` is required.
- **Alternatives**: An icon dependency in bksd (ties every app to one icon set); `ImageVector`/`Painter` parameters (rules out animated or badge-carrying icons).
- **Depends on**: -

### D3 - Selection indicator
- **Question**: How is the selected tab marked?
- **Decision**: A full-height capsule in the onSurface color at 10% behind the selected item, moved with the default spatial spring; item tint changes with the default effects spring; items scale to 92% while pressed.
- **Alternatives**: Tint only (the references all show a capsule).
- **Depends on**: motion-springs D2

### D4 - Minimizing
- **Question**: When and how does the bar minimize?
- **Decision**: Only with a `BarScrollState`. It minimizes when the state's fraction reaches 1 and expands when it returns to 0, so a short reverse scroll does not flicker it. One spring-driven progress value moves all three pieces between their expanded and minimized bounds; the tab row fades out as the selected icon fades in. Selecting a tab, a change in back-stack depth, and tapping the minimized circle expand it.
- **Alternatives**: Following the fraction continuously (pieces would hover half-open under the finger).
- **Depends on**: overlay-scaffold D5

### D5 - Sizes
- **Question**: Which sizes, given spacing is the only size token?
- **Decision**: Bar 64dp, accessory 56dp, minimized pieces 48dp, gaps 8dp, 16dp side margin — all multiples of spacing tokens. The bar reports its expanded height at all times so screen padding does not change while it animates.
- **Alternatives**: Shrinking the reported height (recomposes every screen on each animation frame).
- **Depends on**: -

### D6 - Accessory and action are slots
- **Question**: What do apps put in the extra pieces?
- **Decision**: `accessory` and `trailingAction` are composable slots drawn inside glass the bar supplies; the app fills them and handles its own clicks. Without them the bar is the capsule alone and minimizes to the circle alone.
- **Alternatives**: Data parameters for a search button and a player (bksd would be guessing each app's content).
- **Depends on**: -

## Facts

- Blur, the three-piece minimize and the sliding indicator were checked on the Android emulator (API 37) with the sample - source: screenshots taken during this change
- `rippleClickable` is internal to `:components` - source: `RippleClickable.kt`

## Out of scope

- A bksd icon set or icon button component
- Tab badges
