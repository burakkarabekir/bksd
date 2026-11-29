package com.bksd.design.tokens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { baselineTheme.light.colors }
private val LocalTypography = staticCompositionLocalOf { baselineTheme.light.typography }
private val LocalSpacing = staticCompositionLocalOf { baselineTheme.light.spacing }
private val LocalShapes = staticCompositionLocalOf { baselineTheme.light.shapes }
private val LocalMotion = staticCompositionLocalOf { baselineTheme.light.motion }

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
) {
    val tokens = if (useDark) theme.dark else theme.light
    CompositionLocalProvider(
        LocalColors provides tokens.colors,
        LocalTypography provides tokens.typography,
        LocalSpacing provides tokens.spacing,
        LocalShapes provides tokens.shapes,
        LocalMotion provides tokens.motion,
        content = content,
    )
}

/**
 * Reads the provided tokens in composition. Without a [ProvideTheme] above,
 * every group resolves to [baselineTheme]'s light set, a visually plain
 * placeholder.
 */
public object Tokens {
    public val colors: ColorTokens
        @Composable get() = LocalColors.current
    public val typography: TypographyTokens
        @Composable get() = LocalTypography.current
    public val spacing: SpacingTokens
        @Composable get() = LocalSpacing.current
    public val shapes: ShapeTokens
        @Composable get() = LocalShapes.current
    public val motion: MotionTokens
        @Composable get() = LocalMotion.current
}
