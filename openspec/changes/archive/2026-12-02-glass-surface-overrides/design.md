# Design

## Public API

Changed in `:components` (`com.bksd.components`):

```kotlin
/**
 * A surface of frosted glass: [content] over a fill that blurs whatever [backdrop] marks behind it,
 * clipped to [shape].
 *
 * @param backdrop the content to blur. Without one, or where the platform cannot blur, the fill is
 * the glass tint alone.
 * @param rim whether to draw the 1dp rim from the glass's edge highlight to its edge shade.
 * @param glass the tint, blur radius and rim colours of this surface. Defaults to the theme's glass
 * tokens; pass your own to style one surface differently from the rest of the screen.
 */
@Composable
public fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = Tokens.shapes.full,
    backdrop: GlassBackdropState? = LocalGlassBackdrop.current,
    rim: Boolean = true,
    glass: GlassTokens = Tokens.glass,
    content: @Composable BoxScope.() -> Unit,
)
```

Removed: the five-parameter overload (replaced by the above; **BREAKING** binary, source compatible). No expect/actual. No new dependency.

## Context

`GlassSurface` reads `Tokens.glass` in its first line and builds the Haze style and the rim brush from it. The change is to take that value as a parameter instead. `GlassTokens` already lives in `:design-tokens`, which `:components` exposes as `api`, and is `@Immutable`, so the stability gate is unaffected.

## Goals / Non-Goals

**Goals:**
- One surface can differ from the theme's glass without a nested theme.
- Existing calls keep compiling and rendering exactly as before.

**Non-Goals:**
- New glass properties (saturation, noise), a rim colour parameter, a `GlassTokens.copy` (decisions.md, Out of scope).

## Decisions

- **Parameter position**: after `rim`, before `content`. Every existing call uses named arguments for anything after `modifier` and a trailing lambda, so nothing shifts. Alternative: before `rim`; rejected only to keep the diff of the signature at the end.
- **No kept overload**: nothing is published remotely and the only compiled consumers are in this repo, so a second overload for binary compatibility would be dead surface. The ABI dumps record the change.
- **Implementation**: replace `val glass = Tokens.glass` with the parameter; the `remember(glass, behind)` keys already cover a changing value.
- **Tests**: a UI test cannot read a blur, so the override is tested on the path that can be observed: without a backdrop, a surface given a distinct tint is captured to an image and its centre pixel compared with that tint, and a default surface beside it with the theme's. A screenshot test adds one frame with an overridden surface over the existing list backdrop.
- **Sample**: the catalog's glass entry shows the default surface and one with a stronger tint and larger blur, labelled.
- **Version**: 0.5.1 in `gradle.properties`; CHANGELOG "Changed" entry noting the binary change; README's glass paragraph gains one sentence; AGENTS.md "Current state" gains a 0.5.1 note.

- **KDoc not added (changed during apply)**: `GlassSurface` had no KDoc and Burak's global rule is to add no comments, including KDoc, so the function ships with the signature above and without the doc block. The README sentence documents the parameter.

## Risks / Trade-offs

- [A caller must build all four token values, since `GlassTokens` has no `copy`] → Accepted (D1); with `rim = false` the two edge colours are unused and can repeat the theme's.
- [Per-surface values drift from the theme] → The default stays the theme; the KDoc says when to override.
- [Binary break] → No external binary consumers exist; marked in the proposal and CHANGELOG.
