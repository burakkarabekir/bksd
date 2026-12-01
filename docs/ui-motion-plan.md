# UI and motion plan (target: 0.2.0)

Goal: bring bksd's UI kit up to the current iOS (Liquid Glass) and Android (Material 3 Expressive) feel — spring motion, floating translucent bars that react to scrolling, and press/state feedback on every control — while staying token-only and Compose-only.

## Where we are

- `MotionTokens` has three durations and three easings. No springs, no reduced-motion handling.
- `TabBar` is a full-width opaque row of text labels with a hairline. No icons, no selection animation, no scroll reaction.
- `TopBar` is a fixed opaque 56dp row. `Screen` stacks top bar and content in a `Column`, so content can never scroll under a bar.
- Controls (`Button`, `ListItem`, `Card`, `SegmentedControl`, `TextField`) switch state instantly; only a ripple responds to touch.
- Push/pop are tween slide + fade; predictive back replays the pop; tab switches are instant; no shared elements.
- No blur or translucency anywhere. No Material dependency (by design).

## Target behavior

**The tab bar** (the headline change):

- Floats above content as a rounded glass capsule with icon + label items; content scrolls underneath it.
- A selection indicator slides between items on a spring.
- Scrolling content down minimizes it into three separate glass pieces: the selected tab (icon only, tap to expand), an optional accessory (for example a mini player) shown inline in the middle, and an optional trailing action (for example search). Scrolling back up, or reaching the top, merges them back into the full bar.

Reference screenshots Burak supplied on 2026-12-01 (Instagram, Apple Music, Apple Podcasts) fix the details:

- The selected item sits in a slightly darker rounded capsule inside the bar, not an underline or a tint alone.
- Expanded: the bar holds the tabs, the trailing action is its own circle beside it, and the accessory is a full-width capsule above both.
- Minimized: a circle with the selected tab's icon, the accessory capsule in the middle, the trailing-action circle — one row.
- Light and dark both keep a thin bright rim around each piece.

**Everything else:**

- Springs for anything that moves or resizes; short critically-damped specs for color and alpha.
- Press feedback (slight scale, shape and color shift) on tappable components.
- Top bar with a large title that collapses on scroll and turns glass once content is under it.
- Navigation: spring push/pop, a predictive-back preview that follows the finger, fade-through tab switches, shared elements between screens, sheets that settle on a spring.
- Reduced motion (system setting) swaps spatial animation for fades.

## Changes, in order

Each is one OpenSpec change (decisions → proposal → specs → design → tasks → apply → gates → archive).

| # | Change | Module | What it delivers |
|---|---|---|---|
| 1 | `motion-springs` | design-tokens | Spatial springs (fast/default/slow) and effects specs in `MotionTokens`; reduced-motion flag in the theme; baseline values |
| 2 | `glass-material` | design-tokens, components | Glass tokens (tint, blur radius, edge highlight, shadow) and a `GlassSurface` with a backdrop source; plain translucent fallback where blur is unavailable |
| 3 | `overlay-scaffold` | components | `Screen` lets bars overlay content and hands content its padding; a shared scroll-behavior state (collapse fraction from nested scroll) |
| 4 | `floating-tab-bar` | navigation-ui | The new `TabBar`: icons, sliding indicator, minimize-into-three-pieces, accessory and trailing-action slots |
| 5 | `collapsing-top-bar` | components | Large-title `TopBar` that collapses and turns glass on scroll |
| 6 | `control-motion` | components, paging-ui | Press feedback, animated state changes, sliding `SegmentedControl` thumb, `TextField` label/error motion, snackbar spring, state crossfades in feedback views and `PagedColumn` |
| 7 | `nav-motion` | navigation-ui | Spring push/pop, predictive-back preview, tab fade-through, shared-element scope, sheet spring |
| 8 | `sample-and-release` | sample, docs | Sample adopts everything (icons, search action, accessory demo); README/CHANGELOG; version 0.2.0 |

1–3 are foundations and must land first; 4–7 are independent of each other after that.

## Decisions I recommend

- **One look on both platforms, driven by tokens.** The same floating glass structure on Android and iOS; a theme can turn the glass opaque or the springs stiff. Per-platform component variants would double the surface for an SDK whose point is one token contract.
- **Blur through Haze (stable 1.x line), wrapped behind `GlassSurface`.** Backdrop blur in common Compose code is not something to hand-roll per platform. Wrapping it keeps Haze out of the public API so it can be replaced.
- **Frosted glass, not true Liquid Glass refraction.** Haze's liquid-glass module is experimental and not published; refraction shaders also need Android 13+. The plan targets blur + tint + edge highlight, which is the part users notice, and leaves refraction as a later token-level upgrade.
- **Breaking API in 0.2.0.** `MotionTokens` gains constructor parameters and `TabBar` takes an item (icon + label) instead of a label lambda. Pre-1.0, so a minor bump with the ABI dump updated.
- **No Material 3 dependency.** Expressive ideas (spring scheme, floating bars, shape response) are reimplemented on tokens, as the rest of the kit is.

## Risks and things to verify in the design steps

- Haze version compatible with Compose Multiplatform 1.12.1 and Kotlin 2.4.20; blur cost on low-end Android; Android below 12 gets the translucent fallback.
- Nav3 1.2.x API for predictive-back progress and shared-element scope in common code, and whether iOS edge-swipe back drives the same progress.
- Minimize behavior with nested scrollables, short lists (must not minimize when content does not scroll) and per-tab scroll state.
- Accessibility: tab semantics in the minimized state, 48dp targets on the split pieces, contrast of labels over blurred content.
- Compose stability gate: new state holders and slot lambdas must stay stable.

## Verification

Every change runs the standard gates. UI changes are also checked on the Android emulator and the iOS simulator in light and dark themes, with reduced motion on and off.
