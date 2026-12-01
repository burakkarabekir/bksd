# Decisions: motion-springs

Burak asked on 2026-12-01 to bring bksd's UI and motion up to the current iOS and Android feel and approved `docs/ui-motion-plan.md` ("start doing your plan"). This is change 1 of that plan. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

Motion tokens gain six springs next to the existing durations and easings: fast, default and slow for spatial movement (position, size, shape; a little overshoot) and the same three for effects (color and alpha; never overshoot). A theme is provided with a `reduceMotion` flag the app computes; when it is set, token readers get spatial springs without overshoot and can read the flag to replace movement with fades. A `systemReduceMotion()` helper reads the platform setting. Published signatures change, so this is BREAKING for 0.2.0.

## Decisions

### D1 - Spring token shape
- **Question**: How does a token describe a spring when Compose's `SpringSpec<T>` is generic?
- **Decision**: `MotionSpring(dampingRatio, stiffness)`, an immutable value with `spec<T>(visibilityThreshold)` returning a `SpringSpec<T>`. One token serves offsets, sizes, floats and colors.
- **Alternatives**: `FiniteAnimationSpec<Float>` tokens (cannot animate `Dp`, `IntOffset` or `Color` without a second token per type); Material's `MotionScheme` (needs Material 3).
- **Depends on**: -

### D2 - The spring set
- **Question**: Which springs does the contract hold?
- **Decision**: `fastSpatial`, `defaultSpatial`, `slowSpatial`, `fastEffects`, `defaultEffects`, `slowEffects`, the split Material 3 Expressive uses. Durations and easings stay for timed transitions.
- **Alternatives**: A single spring (cannot serve both a bouncing indicator and a color change); removing durations (navigation and sheets still use them until `nav-motion`).
- **Depends on**: D1

### D3 - Baseline values
- **Question**: What does the baseline theme supply?
- **Decision**: Spatial: fast 0.6 / 800, default 0.8 / 380, slow 0.8 / 200 (damping ratio / stiffness). Effects: fast 1.0 / 3800, default 1.0 / 1600, slow 1.0 / 800.
- **Alternatives**: Stiffer, non-bouncing spatial springs (the plain look this change is meant to leave).
- **Depends on**: D2

### D4 - Reduced motion
- **Question**: How do components honor the system's reduced-motion setting?
- **Decision**: `ProvideTheme(theme, useDark, reduceMotion = false, content)`. With the flag set, the provided motion tokens carry spatial springs with damping ratio raised to at least 1, and `Tokens.reduceMotion` is true so components can swap movement for fades. The module does not read the setting inside `ProvideTheme`; the app passes it, as it does `useDark`.
- **Alternatives**: Reading the setting inside `ProvideTheme` (hides a platform read in the theme and cannot be overridden in previews or tests).
- **Depends on**: D2

### D5 - Reading the system setting
- **Question**: Where does the app get the flag?
- **Decision**: `@Composable systemReduceMotion(): Boolean` in design-tokens. Android: animator duration scale is 0 (observed). iOS: `UIAccessibilityIsReduceMotionEnabled` (observed through its change notification).
- **Alternatives**: Leaving it to each app (every app would write the same two platform reads).
- **Depends on**: D4

## Facts

- 0.1.0 is published; `MotionTokens`' constructor and `ProvideTheme` are in the committed ABI dumps - source: `design-tokens/api`
- On Android, Compose already scales animation time to zero when the system removes animations - source: Compose `MotionDurationScale`

## Out of scope

- Using the springs in components and navigation (changes 4 to 7 of the plan)
- Glass tokens (change 2)
