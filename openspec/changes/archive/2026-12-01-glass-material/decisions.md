# Decisions: glass-material

Change 2 of `docs/ui-motion-plan.md`, which Burak approved on 2026-12-01. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

bksd gets a glass material: a translucent surface that blurs whatever is behind it, with a thin bright rim. The theme supplies the tint, blur radius and rim colors per mode. `GlassSurface` draws it; content that should show through is marked with `Modifier.glassBackdrop(state)`. Without a marked backdrop, or where the platform cannot blur, the surface is the tint alone. Blur comes from the Haze library, kept out of bksd's public API.

## Decisions

### D1 - Blur implementation
- **Question**: What blurs the backdrop on Android and iOS from common code?
- **Decision**: Haze 1.7.2 (`dev.chrisbanes.haze:haze`), an `implementation` dependency of `:components`. It compiled against Compose Multiplatform 1.12.1 / Kotlin 2.4.20 for Android and the iOS simulator.
- **Alternatives**: Haze 2.0 alpha (API still moving; its liquid-glass module is unpublished); own `RenderEffect`/Skia code per platform (a rendering project of its own).
- **Depends on**: -

### D2 - Public shape
- **Question**: How do apps use glass without seeing Haze?
- **Decision**: `GlassBackdropState` (opaque, from `rememberGlassBackdropState()`), `Modifier.glassBackdrop(state)` on the content behind, `GlassSurface(modifier, shape, backdrop, content)`, and `LocalGlassBackdrop` so scaffolds can hand a backdrop to their bars.
- **Alternatives**: Exposing `HazeState` (ties consumers to the library and its version).
- **Depends on**: D1

### D3 - Glass tokens
- **Question**: What does a theme control?
- **Decision**: A new group `GlassTokens(tint, blurRadius, edgeHighlight, edgeShade)` in `DesignTokens`, per mode. The rim is a vertical gradient from highlight to shade. Baseline light: tint white 70%, highlight white 80%, shade black 12%; dark: tint #242424 60%, highlight white 20%, shade white 8%; blur 24dp. A theme makes glass opaque by supplying an opaque tint.
- **Alternatives**: New color roles (the twelve roles are frozen, and blur radius is not a color); a shadow token (a shadow shows through a translucent surface; left out until needed).
- **Depends on**: -

### D4 - Fallback
- **Question**: What renders when nothing can be blurred?
- **Decision**: With no backdrop the surface fills with the tint. With a backdrop on a platform that cannot blur (Android below 12), Haze draws its own tint scrim. No refraction anywhere.
- **Alternatives**: Refusing to render without a backdrop (previews and simple screens would break).
- **Depends on**: D1, D2

## Facts

- Haze 1.7.2 is the last 1.x release and was built against Compose Multiplatform 1.10.0 - source: Haze changelog
- `DesignTokens`' constructor is in the committed ABI dumps - source: `design-tokens/api`

## Out of scope

- Using glass in bars (changes 3 to 5)
- Liquid Glass refraction
