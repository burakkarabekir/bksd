# Decisions: shared-elements

Part of 0.3.0, which Burak asked for on 2026-12-01. Deferred from `nav-motion` in 0.2.0 (its D4) because the Compose API was experimental and its overlay draws above bars. Decided by Claude under the standing mandate.

## Summary

Two screens of a `NavHost` can tag content with the same key, and navigation between them moves that content from its old place to its new one instead of sliding it with its screen. `Modifier.sharedElement(key)` is for content that looks the same on both screens; `Modifier.sharedBounds(key)` is for a container whose content differs. Nothing else is needed: no scope parameters, no opt-in.

## Decisions

### D1 - Public surface
- **Question**: How do screens declare shared content without `SharedTransitionScope` and `AnimatedVisibilityScope` in bksd signatures?
- **Decision**: Two composable modifier factories in `:navigation-ui`, `Modifier.sharedElement(key: Any)` and `Modifier.sharedBounds(key: Any)`. `NavHost` hosts a `SharedTransitionLayout` and provides its scope through an internal composition local; the visibility scope is Nav3's `LocalNavAnimatedContentScope`.
- **Alternatives**: Exposing the scopes (upstream types in every screen signature); a `SharedElement { }` wrapper composable (an extra layout node for what is a modifier upstream).
- **Depends on**: -

### D2 - Motion
- **Question**: Which spec moves the bounds?
- **Decision**: `Tokens.motion.defaultSpatial.withoutOvershoot()`, the spring the push and pop slides use, so the element and its screens settle together. With reduced motion the modifiers do nothing and the element moves with its screen.
- **Alternatives**: The overshooting spatial spring (the element would settle after its screen).
- **Depends on**: -

### D3 - Where it does nothing
- **Question**: What happens outside a `NavHost`, in previews, and in overlay routes?
- **Decision**: Outside a `NavHost` (previews, tests of a single screen) the modifiers return the receiver. Sheet routes clear the scope, so tags inside a sheet do nothing. Dialog routes are not handled specially; tags there are unsupported.
- **Alternatives**: Throwing outside a host (breaks every screen preview).
- **Depends on**: D1

### D4 - Nav3's own shared-entry support
- **Question**: `NavDisplay` takes a `sharedTransitionScope` that wraps every entry in a shared element for multi-pane scenes.
- **Decision**: Not passed. bksd has single-pane scenes only, and wrapping whole entries renders them in the overlay during every push.
- **Depends on**: -

### D5 - Overlay and bars
- **Question**: The shared-transition overlay draws above everything inside the host.
- **Decision**: Accepted. A moving element passes over a screen's own top bar during the transition; the app shell's tab bar sits outside the host and stays above. Checked on the Android emulator with the sample's product row growing into the product page.
- **Depends on**: -

## Facts

- `SharedTransitionLayout`, `sharedElement` and `sharedBounds` carry no experimental annotation in Compose Multiplatform 1.12.1 - source: `animation-1.12.1-sources.jar`, `SharedTransitionScope.kt`
- `NavDisplay` provides `LocalNavAnimatedContentScope` to overlay scenes as well - source: `navigation3-ui-1.2.0-sources.jar`, `NavDisplay.kt`

## Out of scope

- Shared elements across tabs or roots (the display is re-keyed there)
- Custom bounds transforms or resize modes per call
