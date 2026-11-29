# Proposal

## Why

M2's sample use case — a catalog screen rendering every component under two themes — needs a frozen token contract before `:components` can exist: components may read only tokens, and apps must be able to swap entire themes. Nothing defines colors, type, spacing, shapes or motion today.

## What Changes

- New module `:design-tokens`, published as `com.bksd:bksd-design-tokens`:
  - the token contract: 12 color roles, the 15-slot type scale, spacing `space1`–`space8` on a 4dp grid, five shapes, three durations + three easings (D2–D5)
  - `Theme(light, dark)` + `ProvideTheme(theme, useDark) { }` installing static CompositionLocals (D6)
  - the `Tokens` accessor object; reads without a provider resolve to the baseline light set (D7)
  - a public plain baseline `Theme` for previews, tests and quick starts (D8)
- Compose runtime/ui/foundation/animation-core become `api` dependencies; the catalog gains an animation-core entry and a compose ui-test entry (test only) (D9, D10)
- No Material dependency anywhere; no `:foundation` dependency in 0.1 (D9)

No **BREAKING** changes: `bksd-design-tokens` is a new artifact (D10).

## Capabilities

### New Capabilities
- `design-tokens`: the theming contract — which token roles exist, how a theme supplies them for light and dark, and how composables read them.

### Modified Capabilities

None.

## Impact

- Code: new `design-tokens/` module, `settings.gradle.kts`, `bom/build.gradle.kts`, catalog (animation-core, compose ui-test), AGENTS.md current state
- Published artifacts: `bksd-design-tokens` (new), `bksd-bom` (constraint)
- Dependencies: compose runtime/ui/foundation/animation-core (api); org.jetbrains.compose.ui:ui-test (commonTest)
- Consumers: `:components` (M2) reads only this contract; `:navigation-ui` (M4) reads the motion tokens; the sample ships two throwaway themes against it
