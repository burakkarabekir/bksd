# Decisions: nav-motion

Change 7 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

Navigation moves on springs. Pushes and pops slide on the default spatial spring without overshoot. A back gesture previews the pop: the screen being left shrinks and drifts aside while the one underneath fades in, following the gesture. Switching tab or root fades and slightly scales the new content in instead of cutting. Sheets rise and settle on springs. Shared elements between screens are not part of this change.

## Decisions

### D1 - Springs without overshoot for full-screen movement
- **Question**: Spatial springs overshoot; a screen or sheet that overshoots exposes what is behind its edge.
- **Decision**: Screens and sheets use spatial springs through `MotionSpring.withoutOvershoot()`, made public for this. Fades use the effects spring.
- **Alternatives**: A separate "screen" spring token (a seventh spring for one caller); effects springs for movement (wrong family, and too stiff).
- **Depends on**: motion-springs D2

### D2 - Back preview
- **Question**: What does the predictive back gesture show?
- **Decision**: Outgoing screen scales to 90%, slides a quarter of its width toward the trailing edge and fades; incoming screen scales from 96% and fades in. Nav3 scrubs the transition with the gesture.
- **Alternatives**: Replaying the pop slide (what 0.1.0 did; it does not read as a preview).
- **Depends on**: D1

### D3 - Tab and root switches
- **Question**: Tab and root switches cut instantly, because the display is re-keyed (keying kept from add-navigation-ui, where animating both sides crashed logout from a dialog).
- **Decision**: Keep the re-keying and animate only the entering content: alpha 0→1 and scale 98%→100% on the effects spring. The first display of the host does not animate.
- **Alternatives**: `AnimatedContent` across tabs (the outgoing side would have to render a back stack that no longer exists).
- **Depends on**: -

### D4 - Shared elements deferred
- **Question**: The plan listed a shared-element scope.
- **Decision**: Not in this change. Exposing `SharedTransitionScope` puts an experimental Compose API into bksd's public signatures, and its overlay draws above the glass bars; both need a decision and an on-device check of their own.
- **Alternatives**: Shipping it now behind an opt-in annotation.
- **Depends on**: -

### D5 - Sheet fixes found while checking on the emulator
- **Question**: With a sheet open, system back left the app (also in 0.1.0: the host's back handler only looks at the screen under the sheet), and the floating tab bar covered the sheet's content.
- **Decision**: The sheet installs its own back handler that dismisses it, and pads its content by the screen padding (the tab bar's height) instead of the navigation-bar inset.
- **Alternatives**: Hiding the tab bar while a sheet is open (the app's choice; the sheet must be usable either way).
- **Depends on**: overlay-scaffold D2

## Facts

- Pushes, pops and tab switches were exercised on the Android emulator - source: this change
- In 0.1.0, back with the About sheet open on the Settings tab went to the launcher - source: the `v0.1.0` sample built in a worktree and run on the emulator
- The iOS edge-swipe back gesture was not checked - source: not run

## Out of scope

- Shared elements (D4)
- Sheet detents
