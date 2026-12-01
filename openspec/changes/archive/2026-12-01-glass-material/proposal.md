# Proposal

## Why

Floating bars over scrolling content need a material that keeps their labels readable while the content shows through. bksd has only opaque surfaces.

## What Changes

- `GlassTokens` group in the token contract with baseline values (D3) — **BREAKING**: `DesignTokens`' constructor gains `glass`
- `GlassSurface`, `GlassBackdropState`, `rememberGlassBackdropState()`, `Modifier.glassBackdrop`, `LocalGlassBackdrop` in `:components` (D2, D4)
- New dependency: Haze 1.7.2, `implementation` in `:components` (D1)
- The sample catalog shows a glass surface

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `design-tokens`: the role set gains glass tokens (MODIFIED).
- `components`: glass surface (ADDED).

## Impact

- Code: `:design-tokens`, `:components`, the sample's themes and catalog, version catalog
- ABI dumps of `:design-tokens` (BREAKING) and `:components` (additive) change
