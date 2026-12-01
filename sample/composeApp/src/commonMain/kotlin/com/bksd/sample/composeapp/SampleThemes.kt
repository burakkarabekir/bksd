package com.bksd.sample.composeapp

import androidx.compose.ui.graphics.Color
import com.bksd.design.tokens.ColorTokens
import com.bksd.design.tokens.DesignTokens
import com.bksd.design.tokens.Theme
import com.bksd.design.tokens.baselineTheme

private fun tokensWith(
    colors: ColorTokens,
    base: DesignTokens,
): DesignTokens =
    DesignTokens(
        colors = colors,
        typography = base.typography,
        spacing = base.spacing,
        shapes = base.shapes,
        motion = base.motion,
        glass = base.glass,
    )

internal val sampleThemeA: Theme =
    Theme(
        light =
            tokensWith(
                colors =
                    ColorTokens(
                        background = Color(0xFFF2FBF9),
                        onBackground = Color(0xFF0E2A26),
                        surface = Color(0xFFFFFFFF),
                        onSurface = Color(0xFF0E2A26),
                        surfaceVariant = Color(0xFFD7EEE9),
                        onSurfaceVariant = Color(0xFF3F5B56),
                        accent = Color(0xFF00897B),
                        onAccent = Color(0xFFFFFFFF),
                        outline = Color(0xFF9DBDB7),
                        error = Color(0xFFB3261E),
                        onError = Color(0xFFFFFFFF),
                        scrim = Color(0x80000000),
                    ),
                base = baselineTheme.light,
            ),
        dark =
            tokensWith(
                colors =
                    ColorTokens(
                        background = Color(0xFF0B1715),
                        onBackground = Color(0xFFD9ECE8),
                        surface = Color(0xFF13221F),
                        onSurface = Color(0xFFD9ECE8),
                        surfaceVariant = Color(0xFF1E332F),
                        onSurfaceVariant = Color(0xFFA6C3BD),
                        accent = Color(0xFF4DD0C0),
                        onAccent = Color(0xFF00332D),
                        outline = Color(0xFF42605A),
                        error = Color(0xFFF2B8B5),
                        onError = Color(0xFF601410),
                        scrim = Color(0x80000000),
                    ),
                base = baselineTheme.dark,
            ),
    )

internal val sampleThemeB: Theme =
    Theme(
        light =
            tokensWith(
                colors =
                    ColorTokens(
                        background = Color(0xFFFAF6FF),
                        onBackground = Color(0xFF241A33),
                        surface = Color(0xFFFFFFFF),
                        onSurface = Color(0xFF241A33),
                        surfaceVariant = Color(0xFFE9DFF8),
                        onSurfaceVariant = Color(0xFF55486B),
                        accent = Color(0xFF7C4DFF),
                        onAccent = Color(0xFFFFFFFF),
                        outline = Color(0xFFB7A8D4),
                        error = Color(0xFFB3261E),
                        onError = Color(0xFFFFFFFF),
                        scrim = Color(0x80000000),
                    ),
                base = baselineTheme.light,
            ),
        dark =
            tokensWith(
                colors =
                    ColorTokens(
                        background = Color(0xFF150F20),
                        onBackground = Color(0xFFE7DFF5),
                        surface = Color(0xFF1F1730),
                        onSurface = Color(0xFFE7DFF5),
                        surfaceVariant = Color(0xFF2C2142),
                        onSurfaceVariant = Color(0xFFBCAEDB),
                        accent = Color(0xFFB39DFF),
                        onAccent = Color(0xFF2A1A54),
                        outline = Color(0xFF55456F),
                        error = Color(0xFFF2B8B5),
                        onError = Color(0xFF601410),
                        scrim = Color(0x80000000),
                    ),
                base = baselineTheme.dark,
            ),
    )
