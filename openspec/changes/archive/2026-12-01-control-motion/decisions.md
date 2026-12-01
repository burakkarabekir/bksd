# Decisions: control-motion

Change 6 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

Controls stop switching state instantly. Buttons shrink slightly while pressed and fade between their colors; the segmented control's selection slides to the chosen segment; the text field's border and label change color on focus and error, and its error text grows in; the snackbar slides up and fades; the onboarding page indicator stretches the current dot. Everything uses the spring tokens, so reduced motion and theme changes apply automatically. No public signature changes.

## Decisions

### D1 - Press feedback
- **Question**: Which components respond to a press beyond the ripple?
- **Decision**: Buttons scale to 96% on the fast spatial spring, through an internal `pressScale` option on the kit's clickable. Rows (`ListItem`, `SettingsRow`) keep the ripple only.
- **Alternatives**: Scaling rows (full-width rows that shrink pull away from the screen edges).
- **Depends on**: motion-springs D2

### D2 - State changes
- **Question**: Which state changes animate, and with which spring?
- **Decision**: Colors (button style/enabled, segment text, text field border and label, indicator dots) use the default effects spring. Movement and size (segmented thumb, indicator dot width, error text height, snackbar entry) use the default spatial spring; the snackbar leaves on the effects spring so it does not bounce on the way out.
- **Alternatives**: One spring for both (colors would overshoot).
- **Depends on**: motion-springs D2

### D3 - Text field focus
- **Question**: The text field had no focused look.
- **Decision**: Border and label take the accent color while focused; error wins over focus.
- **Alternatives**: A thicker border on focus (shifts the content by a pixel).
- **Depends on**: -

## Facts

- Compose scales animation time to zero when Android removes animations, and the theme removes spring overshoot under reduced motion - source: motion-springs

## Out of scope

- Crossfading `PagedColumn`'s loading, error, empty and list states: deferred, because swapping the list in an animated container interferes with the scroll-anchor fix made in add-store-db; it needs its own change and on-device check
- Haptics
