# Decisions: collapsing-top-bar

Change 5 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

The top bar becomes glass and reaches up under the status bar. Given a scroll state its glass is invisible while the content is at the top and fades in as the content scrolls under it. With `largeTitle`, a second, larger title sits below the bar's row; as the content scrolls it slides up and fades while the small title in the row fades in. The scroll state gains a second mode that only expands again when the content is back at the top, which is what a large title needs.

## Decisions

### D1 - The bar covers the status bar
- **Question**: Content scrolling under a glass bar would show sharp in the status-bar strip above it.
- **Decision**: `Screen` places the top bar at the very top and no longer offsets it; `TopBar` pads its row by the inherited screen padding or, at the root, the status-bar inset. Custom top bars do the same.
- **Alternatives**: A separate status-bar scrim (a second glass piece to keep in step with the bar).
- **Depends on**: overlay-scaffold D2, D3

### D2 - Glass fades in with scroll
- **Question**: When is the bar's background visible?
- **Decision**: Without a scroll state: always (for a large-title bar without one: never, the title sits on the page). With one: opacity equals the collapse fraction. The glass has no rim (`GlassSurface(rim = false)`, new parameter).
- **Alternatives**: Always-on glass (a bar-shaped band over content that has not moved reads as a second background).
- **Depends on**: glass-material D2

### D3 - Large title
- **Question**: How does the large title collapse?
- **Decision**: `largeTitle = true` adds a 56dp area under the 56dp row with the title in `headlineLarge`. It moves up by the collapse fraction of its height and fades out twice as fast; the row's title fades in and is hidden from accessibility in this mode, so the title is announced once, as a heading. The glass shrinks with it. The bar reports its expanded height at all times.
- **Alternatives**: Shrinking the reported height (screen padding would change on every scroll frame).
- **Depends on**: D2

### D4 - Expand-at-top mode
- **Question**: The tab bar's scroll state expands on any reverse scroll; a large title that reappears mid-list would cover content.
- **Decision**: `BarScrollMode.ExpandAtTop`: the state tracks how far the content has scrolled from the top (not clamped to the collapse distance) and resets when scroll is left over at the top. `ExpandOnScrollUp` stays the default. The state is saved with the screen (`rememberSaveable`) so a restored list and its bar agree.
- **Alternatives**: Reading `LazyListState` (ties the bar to one list type).
- **Depends on**: overlay-scaffold D5

### D5 - Opaque backdrop
- **Question**: On the emulator the top bar's glass showed the text behind it sharp, while the tab bar blurred correctly.
- **Decision**: `Screen` draws its background inside the marked backdrop, and `GlassSurface` gives the blur the background color to draw first. A backdrop with a transparent background blurs to faint smears through which the sharp content stays visible; the tab bar only worked because the screens inside it painted an opaque background.
- **Alternatives**: Leaving it to each screen to paint a background inside its content.
- **Depends on**: glass-material D1

### D6 - Pull-to-refresh under a bar
- **Question**: A list that scrolls under the top bar hides the pull indicator behind it.
- **Decision**: `PullToRefreshBox(indicatorPadding = …)` (new, default 0); `PagedColumn` passes its top content padding.
- **Alternatives**: Keeping lists below the bar (no scroll-under, no glass effect).
- **Depends on**: -

## Facts

- The top bar glass, large title collapse and blur were checked on the Android emulator (API 37) - source: screenshots taken during this change
- Haze records a backdrop into a layer and blurs that layer; a transparent layer stays transparent - source: Haze 1.7.2 `HazeSourceNode`, `BlurEffect`

## Out of scope

- Glass buttons for navigation and actions
- Search fields in the bar
