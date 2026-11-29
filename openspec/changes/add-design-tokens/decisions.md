# Decisions: add-design-tokens

Confirmed with Burak on 2026-11-29.

## Summary

`:design-tokens` freezes the token contract: 12 color roles, the Material-parity 15-slot type scale, a numeric 4dp spacing grid (space1–space8), five corner shapes, and three durations plus three easings for motion. `Theme(light, dark)` enforces the both-modes rule by type; `ProvideTheme(theme, useDark)` installs static locals read through the `Tokens` object, falling back to a public plain baseline theme. No Material anywhere.

## Decisions

### D1 - Contract shape and growth
- **Question**: What is the top-level token structure and how does it grow?
- **Decision**: `DesignTokens(colors, typography, spacing, shapes, motion)`; every token class is a regular `@Immutable` class (no data classes). Adding a token is a new constructor parameter, a public API change marked **BREAKING** per the standing ABI rule.
- **Alternatives**: Data classes (freeze `copy`/`componentN`); builder pattern.
- **Depends on**: -

### D2 - Color roles
- **Question**: Which color roles does 0.1 freeze?
- **Decision**: Twelve: background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, accent, onAccent, outline, error, onError, scrim.
- **Alternatives**: Minimal 8; Material-parity 25+.
- **Why**: Covers the sample flow's components without Material's theming burden.
- **Depends on**: D1

### D3 - Type scale
- **Question**: Which type slots?
- **Decision**: Material-parity 15: displayLarge/Medium/Small, headlineLarge/Medium/Small, titleLarge/Medium/Small, bodyLarge/Medium/Small, labelLarge/Medium/Small, each a `TextStyle`.
- **Alternatives**: Six slots; nine slots.
- **Why**: The user prefers the familiar full scale over a compact one.
- **Depends on**: D1

### D4 - Spacing
- **Question**: What shape does the spacing scale take?
- **Decision**: Numeric 4dp grid: `space1`(4dp) through `space8`(32dp).
- **Alternatives**: T-shirt names (xs–xxl).
- **Depends on**: D1

### D5 - Shapes and motion
- **Question**: Which shape and motion slots?
- **Decision**: Shapes: none, small, medium, large, full (`Shape` values). Motion: durations fast 150ms, medium 300ms, slow 500ms, and standard, emphasized and exit `Easing`s. navigation-ui's default transitions (M4) read the motion tokens.
- **Alternatives**: Three shapes; durations without easings.
- **Depends on**: D1

### D6 - Theme carries light and dark
- **Question**: What carries light/dark, given a theme must provide every token for both and design-tokens cannot depend on :state?
- **Decision**: `Theme(light: DesignTokens, dark: DesignTokens)`; `ProvideTheme(theme, useDark, content)` picks the set. The app computes `useDark` from `ThemeMode` plus the system setting at its edge.
- **Alternatives**: Provider takes one resolved set, pairing by convention.
- **Why**: The both-modes rule becomes unrepresentable to violate.
- **Depends on**: D1

### D7 - Access and no-provider behavior
- **Question**: How do composables read tokens, and what happens without a provider?
- **Decision**: Through the `Tokens` object (`Tokens.colors`, `.typography`, `.spacing`, `.shapes`, `.motion`), each a `@Composable` getter over a static CompositionLocal. Without a provider, reads resolve to the baseline light set, documented.
- **Alternatives**: Exposed `Local*` values; erroring locals.
- **Why**: Terse call sites; lenient default keeps previews and tests small.
- **Depends on**: D6, D8

### D8 - Public baseline theme
- **Question**: Does the module ship a theme?
- **Decision**: Yes: a public, deliberately plain grayscale-plus-one-accent `Theme` (light and dark), documented as a placeholder for previews, tests and quick starts. The sample still ships its own two throwaway themes.
- **Alternatives**: Internal preview-only; none.
- **Depends on**: D6

### D9 - Build and dependencies
- **Question**: Which conventions and dependency scopes?
- **Decision**: `cmp.library` plus publish/ktlint/detekt/kover. Compose runtime, ui, foundation and animation-core become `api` (Color, TextStyle, Dp, Shape, Easing appear in signatures). No `:foundation` dependency in 0.1 — nothing needs it (deviation from the plan's module-map row, recorded here).
- **Alternatives**: implementation scope (hides types consumers must name); adding foundation unused.
- **Depends on**: D1

### D10 - Testing and compatibility
- **Question**: How is the contract tested, and is anything breaking?
- **Decision**: Plain commonTests pin the contract values (spacing grid, motion defaults, baseline completeness); a `*UiTest` with `runComposeUiTest` (iOS-simulator gate) proves ProvideTheme selects light vs dark and `Tokens` reads the provided sets. Purely additive; `bksd-design-tokens` is a new artifact.
- **Alternatives**: UI-test-only coverage.
- **Depends on**: D6, D7

## Facts

- The components skill requires role-named tokens, a theme providing every token for light and dark, and no Material lookups - source: `.claude/skills/bksd-components/SKILL.md`
- M2 is done when the sample catalog screen renders every component under two themes - source: `docs/plan.md` section 11
- `Easing` lives in compose animation-core; `TextStyle` in compose ui-text (via ui); `Shape` in compose ui graphics - source: Compose Multiplatform artifact layout
- UI test classes end in `UiTest` and run on the iOS simulator only - source: `AGENTS.md` Testing

## Out of scope

- Dynamic/platform color extraction
- Elevation, blur and iconography tokens
- Density scaling and font-scale clamping (system scale is respected by rule)
- String resources (components module concern)

## Deferred

- Whether motion tokens grow spring specs - settle before: the M4 navigation-ui design
