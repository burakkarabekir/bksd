# Decisions: glass-surface-overrides

Confirmed with Burak on 2026-12-02.

## Summary

`GlassSurface` gains one optional parameter, `glass: GlassTokens`, defaulting to the theme's glass tokens, so a single surface can use its own tint and blur radius. Nothing else about the surface changes. The need comes from the water app, whose orb and day counter are two glass surfaces with different blur and fill on one screen. bksd becomes 0.5.1.

## Decisions

### D1 - Shape of the override
- **Question**: How does `GlassSurface` accept a per-call blur and tint?
- **Decision**: One parameter `glass: GlassTokens = Tokens.glass`, placed after `rim`. The surface reads tint, blur radius and rim colours from it.
- **Alternatives**: Two optional parameters `tint: Color` and `blurRadius: Dp` (recommended).
- **Why**: Not stated.
- **Depends on**: -

### D2 - Rim
- **Question**: Who draws the water app's plain 1 px borders, which differ from the gradient rim?
- **Decision**: The app, with `rim = false`. No rim-colour parameter is added. (A caller that keeps the rim can still set its two colours through `glass`.)
- **Alternatives**: A single rim colour override.
- **Why**: A border modifier already does it.
- **Depends on**: D1

### D3 - Saturation
- **Question**: The design raises the glass's saturation to 1.3 and Haze 1.7.2 has no such setting. What does this change do?
- **Decision**: Leave it out. Revisit only if the difference is visible on device.
- **Alternatives**: A later bksd change to investigate a custom effect.
- **Why**: -
- **Depends on**: -

### D4 - Version
- **Question**: How is bksd versioned for this addition?
- **Decision**: 0.5.1, with a CHANGELOG entry. Tagging and pushing stay Burak's call.
- **Alternatives**: 0.6.0; no bump, under an Unreleased heading.
- **Why**: Same as 0.2.1, which also added a small public API.
- **Depends on**: -

### D5 - Why an SDK change (settled in the water app's interview)
- **Question**: (mono-water-app `add-app-shell`, D12 and D17.)
- **Decision**: The override goes into bksd rather than the app calling Haze directly. Code may be added to bksd when it would be shared across apps; SDKs never depend on an application.
- **Alternatives**: Haze directly in the app; `GlassSurface` unchanged with one surface off-design.
- **Why**: Burak: "you can add codes to sdk if it'd be a shared code across apps, sdk's should not depend on the applications."
- **Depends on**: -

## Facts

- `GlassSurface(modifier, shape, backdrop, rim, content)` reads tint, blur radius and both rim colours from `Tokens.glass`; without a backdrop it draws the tint alone - source: `components/src/commonMain/kotlin/com/bksd/components/GlassSurface.kt`
- `GlassTokens(tint, blurRadius, edgeHighlight, edgeShade)` is `@Immutable`, has a public constructor and no `copy` - source: `design-tokens/src/commonMain/kotlin/com/bksd/design/tokens/GlassTokens.kt`
- Haze 1.7.2's `HazeStyle` has `backgroundColor`, `tints`, `blurRadius`, `noiseFactor`, `fallbackTint` and nothing for saturation - source: `haze-1.7.2-sources.jar`, `commonMain/dev/chrisbanes/haze/HazeStyle.kt`
- Callers today: `TopBar` (1) in `:components`, `TabBar` (3) in `:navigation-ui`, one screenshot test and three UI tests; all use named arguments and a trailing content lambda, so they compile unchanged - source: `grep "GlassSurface("`
- Both ABI dumps list `GlassSurface` with its current parameter list, so they change - source: `components/api/components.klib.api`, `components/api/android/components.api`
- The water app needs blur 20 with a 62% white fill (orb) and blur 14 with a 55% white fill (counter) in light, 8% and 10% in dark - source: `mono-water-app/docs/mono-water-design-handoff.md`, sections 4 and 5

## Out of scope

- Saturation or any other new glass property (D3).
- A rim colour or rim width parameter (D2).
- A `copy` function on `GlassTokens`, or any change to `:design-tokens`.
- Changing how `TopBar` or `TabBar` look.
- Anything in the water app's repo.

## Deferred

- Whether the missing saturation is visible on device - settle before: the water app's `add-app-shell` is archived
