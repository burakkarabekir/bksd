# Decisions: release-0-2

Change 8 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

The UI and motion work is gathered as version 0.2.0: the version property, README and CHANGELOG say 0.2.0, and the sample uses every new piece. Nothing is published by this change; publishing happens when Burak pushes `main` and the `v0.2.0` tag.

## Decisions

### D1 - Version
- **Question**: Which version carries the UI and motion changes?
- **Decision**: 0.2.0. Several published signatures changed (`MotionTokens`, `DesignTokens`, `ProvideTheme`, `Screen`, `TabBar`), and before 1.0 a minor bump marks a breaking release.
- **Alternatives**: 0.1.1 (hides breaking changes in a patch number).
- **Depends on**: -

### D2 - Not pushed, not tagged
- **Question**: Does this change release 0.2.0?
- **Decision**: No. It sets `version=0.2.0` and marks the CHANGELOG entry "unreleased". Pushing and tagging are Burak's call each time.
- **Alternatives**: Tagging locally (a local tag invites an accidental push).
- **Depends on**: D1

### D3 - Sample
- **Question**: What does the sample still need?
- **Decision**: Settings scrolls under its large-title bar (its last row was hidden behind the taller floating bar). Everything else was adopted in the changes that introduced it.
- **Alternatives**: -
- **Depends on**: -

## Facts

- The sample was run on the Android emulator (API 37) and the iOS simulator (iOS 27.2): glass bars blur, the tab bar minimizes into three pieces on scroll, the large title collapses, dark and light themes - source: screenshots taken on 2026-12-01
- Not checked: reduced motion on a device, the iOS edge-swipe back gesture, blur performance on low-end Android, Android below 12 (tint fallback) - source: not run

## Out of scope

- Shared elements and `PagedColumn` state crossfades (deferred in changes 6 and 7)
- Liquid Glass refraction
