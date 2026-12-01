# Decisions: platform-loading-indicator

Burak asked on 2026-12-01 whether bksd could use native components such as the iOS system loading indicator, and chose the drawn option ("Yes, drawn") over embedding the UIKit view. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

Loading indicators follow the platform. On iOS every bksd loading state shows the system-style spinner — eight ticks fading around a circle — drawn in Compose; on Android it stays the rotating arc. An app can force one style everywhere. The indicator is also available on its own as `LoadingIndicator`. Nothing embeds a UIKit view.

## Decisions

### D1 - Drawn, not embedded
- **Question**: Real `UIActivityIndicatorView` or a drawn copy?
- **Decision**: Drawn (Burak's choice). The indicator sits inside buttons, under glass bars and in animated content, where an embedded UIKit view does not take part in Compose's clipping, alpha or blur.
- **Alternatives**: `UIKitView` interop (the real control, but unreliable in exactly those places and heavier in lists).
- **Depends on**: -

### D2 - Style switch
- **Question**: The UI plan decided "one look on both platforms". How is this exception controlled?
- **Decision**: `LoadingIndicatorStyle { Platform, Arc, Ticks }` provided through `LocalLoadingIndicatorStyle`, default `Platform` (iOS: Ticks, Android: Arc). A local in `:components`, not a token, so the token contract and 0.2.0's signatures do not change.
- **Alternatives**: A field in `DesignTokens` (breaking again one day after 0.2.0).
- **Depends on**: -

### D3 - Public indicator
- **Question**: Apps had `LoadingView` (a padded, centered block) but no bare spinner.
- **Decision**: `LoadingIndicator(modifier, color, size, style)` is public and announced as indeterminate progress. Default color: accent for the arc, onSurfaceVariant for ticks (the system spinner is neutral, not tinted).
- **Alternatives**: Keeping it internal (apps would draw their own and miss the style switch).
- **Depends on**: D2

### D4 - Pull-to-refresh
- **Question**: What does the pull indicator show in ticks style?
- **Decision**: While pulling, ticks appear one by one with the pull distance; while refreshing they spin. The round badge stays.
- **Alternatives**: Arc while pulling and ticks while refreshing (two looks in one gesture).
- **Depends on**: D2

## Facts

- `LoadingArc` was used by `Button`, `LoadingView` and `PullIndicator`; paging rows use `LoadingView` - source: grep of the repo
- The spinner's revolution time (800 ms) and the arc's (900 ms) are fixed in the component, as the arc's already was - source: `LoadingArc.kt`

## Out of scope

- Other platform-styled controls (switches, pickers, alerts)
- UIKit interop
