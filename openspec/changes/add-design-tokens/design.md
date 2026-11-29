# Design

## Public API

All declarations are additive, in `com.bksd.design.tokens` (module :design-tokens), pure commonMain — no expect/actual. Token classes are regular `@Immutable` classes; KDoc on the real declarations follows the patterns shown here (one representative per group for brevity; every public declaration gets KDoc).

```kotlin
/** The twelve color roles a theme supplies. Roles, not values: name by use, never by hue. */
@Immutable
public class ColorTokens(
    public val background: Color,
    public val onBackground: Color,
    public val surface: Color,
    public val onSurface: Color,
    public val surfaceVariant: Color,
    public val onSurfaceVariant: Color,
    public val accent: Color,
    public val onAccent: Color,
    public val outline: Color,
    public val error: Color,
    public val onError: Color,
    public val scrim: Color,
)

/** The fifteen-slot type scale. */
@Immutable
public class TypographyTokens(
    public val displayLarge: TextStyle,
    public val displayMedium: TextStyle,
    public val displaySmall: TextStyle,
    public val headlineLarge: TextStyle,
    public val headlineMedium: TextStyle,
    public val headlineSmall: TextStyle,
    public val titleLarge: TextStyle,
    public val titleMedium: TextStyle,
    public val titleSmall: TextStyle,
    public val bodyLarge: TextStyle,
    public val bodyMedium: TextStyle,
    public val bodySmall: TextStyle,
    public val labelLarge: TextStyle,
    public val labelMedium: TextStyle,
    public val labelSmall: TextStyle,
)

/** The 4dp spacing grid: space1 = 4.dp … space8 = 32.dp. */
@Immutable
public class SpacingTokens(
    public val space1: Dp,
    public val space2: Dp,
    public val space3: Dp,
    public val space4: Dp,
    public val space5: Dp,
    public val space6: Dp,
    public val space7: Dp,
    public val space8: Dp,
)

/** Corner shapes from none to a fully rounded pill. */
@Immutable
public class ShapeTokens(
    public val none: Shape,
    public val small: Shape,
    public val medium: Shape,
    public val large: Shape,
    public val full: Shape,
)

/** Durations in milliseconds and the easings bksd animations use. */
@Immutable
public class MotionTokens(
    public val fastMillis: Int,
    public val mediumMillis: Int,
    public val slowMillis: Int,
    public val standardEasing: Easing,
    public val emphasizedEasing: Easing,
    public val exitEasing: Easing,
)

/** One complete, resolved token set for a single mode. */
@Immutable
public class DesignTokens(
    public val colors: ColorTokens,
    public val typography: TypographyTokens,
    public val spacing: SpacingTokens,
    public val shapes: ShapeTokens,
    public val motion: MotionTokens,
)

/** A bksd theme: a complete token set for light and one for dark. */
@Immutable
public class Theme(
    public val light: DesignTokens,
    public val dark: DesignTokens,
)

/**
 * Installs [theme] for [content], selecting the dark set when [useDark] is
 * true. The app computes [useDark] from its ThemeMode and the system setting;
 * this module never reads shared app state.
 */
@Composable
public fun ProvideTheme(
    theme: Theme,
    useDark: Boolean,
    content: @Composable () -> Unit,
)

/**
 * Reads the provided tokens in composition. Without a [ProvideTheme] above,
 * every group resolves to [baselineTheme]'s light set.
 */
public object Tokens {
    public val colors: ColorTokens @Composable get
    public val typography: TypographyTokens @Composable get
    public val spacing: SpacingTokens @Composable get
    public val shapes: ShapeTokens @Composable get
    public val motion: MotionTokens @Composable get
}

/**
 * A deliberately plain placeholder theme (grayscale plus one accent), complete
 * for light and dark: for previews, tests and quick starts, not shipping UIs.
 */
public val baselineTheme: Theme
```

## Context

See proposal.md — Why, and the delta spec for behavior. Constraints: the components skill (role naming, both-modes rule, no Material), explicit API, committed ABI dumps, and the standing regular-class rule for growable types.

## Goals / Non-Goals

**Goals:**
- A contract `:components` can rely on exclusively, frozen in one place
- Theme swapping that recomposes readers, with the both-modes rule unrepresentable to violate

**Non-Goals:**
- Dynamic color, elevation/blur/icon tokens, density scaling, string resources (decisions: Out of scope)

## Decisions

- **One static CompositionLocal per token group** (`staticCompositionLocalOf`), defaulting to the baseline light group. Static locals suit whole-theme swaps (full-subtree invalidation on a rare event) and make group reads cheap. Alternative: one local holding `DesignTokens` — a single theme swap then invalidates identically, but group getters chase two indirections; per-group locals also let a future scoped override replace one group.
- **`Tokens` getters are `@Composable`** rather than exposing the locals, keeping the local instances private and the call sites terse (D7).
- **Baseline values**: grayscale ramp for surfaces/backgrounds, one blue-ish accent, system `FontFamily.Default` type ramp matching Material sizing conventions, shapes 0/4/8/16/50% and motion 150/300/500ms with cubic-bezier standard (0.2,0,0,1), emphasized (0.05,0.7,0.1,1), exit (0.3,0,1,1). Deliberately unremarkable so nobody ships it unknowingly.
- **Durations as `Int` milliseconds** (`fastMillis`) rather than `Duration`: Compose animation APIs take `Int` millis; no conversion at every call site.
- **api scope** for compose runtime/ui/foundation/animation-core: `Color`, `TextStyle`, `Dp`, `Shape`, `Easing` are in signatures (D9).
- **UI verification via `runComposeUiTest`** in a class named `ThemeProvisionUiTest`, so it runs on the iOS-simulator gate per the testing policy; contract values are pinned by plain commonTests runnable on both gates.

## Risks / Trade-offs

- [15-slot typography is a large frozen surface] → chosen deliberately (D3); pre-0.1 breaking changes remain allowed and marked.
- [Lenient no-provider fallback can hide a missing ProvideTheme] → the baseline is visually unmistakable placeholder-gray; documented in `Tokens` KDoc.
- [Adding a token later breaks constructors] → standing rule: plan in a design, update dumps, mark BREAKING.

## Migration Plan

Additive only: a new artifact and catalog entries. No consumers exist outside this repo.
