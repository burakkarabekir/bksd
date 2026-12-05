# Proposal

## Why

A screen can only have one kind of glass today, because `GlassSurface` takes its tint and blur from the theme alone. The water app, the first app built on bksd, shows two glass surfaces with different blur and fill at once (orb and day counter), and any app with more than one glass element will meet the same limit.

Use case: the water app's first screen (`mono-water-app`, change `add-app-shell`). The sample's component catalog shows the override beside a default surface.

## What Changes

- `GlassSurface` gains `glass: GlassTokens = Tokens.glass`. A call that passes it uses that tint, blur radius and rim colours; a call that does not behaves as before. **BREAKING** for compiled consumers only: the function's binary signature changes. Source stays compatible.
- The sample catalog shows a second glass surface with its own values.
- Version 0.5.1, CHANGELOG, README and AGENTS.md updated; ABI dumps of `:components` regenerated.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `components`: the "Glass surface" requirement no longer says the fill is styled only by the theme's glass tokens; a surface can be given its own.

## Impact

- `components/src/commonMain/kotlin/com/bksd/components/GlassSurface.kt`, its tests, one new screenshot baseline, `components/api/` dumps.
- `sample/composeApp` catalog screen.
- `gradle.properties`, `CHANGELOG.md`, `README.md`, `AGENTS.md`.
- No new dependency. `:navigation-ui` recompiles against the new signature without source changes.
