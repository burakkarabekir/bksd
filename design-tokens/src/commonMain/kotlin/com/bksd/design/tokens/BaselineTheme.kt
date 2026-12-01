package com.bksd.design.tokens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
): TextStyle = TextStyle(fontSize = size.sp, lineHeight = lineHeight.sp, fontWeight = weight)

private val baselineTypography: TypographyTokens =
    TypographyTokens(
        displayLarge = style(57, 64),
        displayMedium = style(45, 52),
        displaySmall = style(36, 44),
        headlineLarge = style(32, 40),
        headlineMedium = style(28, 36),
        headlineSmall = style(24, 32),
        titleLarge = style(22, 28),
        titleMedium = style(16, 24, FontWeight.Medium),
        titleSmall = style(14, 20, FontWeight.Medium),
        bodyLarge = style(16, 24),
        bodyMedium = style(14, 20),
        bodySmall = style(12, 16),
        labelLarge = style(14, 20, FontWeight.Medium),
        labelMedium = style(12, 16, FontWeight.Medium),
        labelSmall = style(11, 16, FontWeight.Medium),
    )

private val baselineSpacing: SpacingTokens =
    SpacingTokens(
        space1 = 4.dp,
        space2 = 8.dp,
        space3 = 12.dp,
        space4 = 16.dp,
        space5 = 20.dp,
        space6 = 24.dp,
        space7 = 28.dp,
        space8 = 32.dp,
    )

private val baselineShapes: ShapeTokens =
    ShapeTokens(
        none = RoundedCornerShape(0.dp),
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(16.dp),
        full = RoundedCornerShape(percent = 50),
    )

private val baselineMotion: MotionTokens =
    MotionTokens(
        fastMillis = 150,
        mediumMillis = 300,
        slowMillis = 500,
        standardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
        emphasizedEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f),
        exitEasing = CubicBezierEasing(0.3f, 0f, 1f, 1f),
        fastSpatial = MotionSpring(dampingRatio = 0.6f, stiffness = 800f),
        defaultSpatial = MotionSpring(dampingRatio = 0.8f, stiffness = 380f),
        slowSpatial = MotionSpring(dampingRatio = 0.8f, stiffness = 200f),
        fastEffects = MotionSpring(dampingRatio = 1f, stiffness = 3800f),
        defaultEffects = MotionSpring(dampingRatio = 1f, stiffness = 1600f),
        slowEffects = MotionSpring(dampingRatio = 1f, stiffness = 800f),
    )

private val baselineLightGlass: GlassTokens =
    GlassTokens(
        tint = Color(0xB3FFFFFF),
        blurRadius = 24.dp,
        edgeHighlight = Color(0xCCFFFFFF),
        edgeShade = Color(0x1F000000),
    )

private val baselineDarkGlass: GlassTokens =
    GlassTokens(
        tint = Color(0x99242424),
        blurRadius = 24.dp,
        edgeHighlight = Color(0x33FFFFFF),
        edgeShade = Color(0x14FFFFFF),
    )

/**
 * A deliberately plain placeholder theme (grayscale plus one accent), complete
 * for light and dark: for previews, tests and quick starts, not shipping UIs.
 */
public val baselineTheme: Theme =
    Theme(
        light =
            DesignTokens(
                colors =
                    ColorTokens(
                        background = Color(0xFFFAFAFA),
                        onBackground = Color(0xFF1A1A1A),
                        surface = Color(0xFFFFFFFF),
                        onSurface = Color(0xFF1A1A1A),
                        surfaceVariant = Color(0xFFE6E6E6),
                        onSurfaceVariant = Color(0xFF4D4D4D),
                        accent = Color(0xFF3B6FD4),
                        onAccent = Color(0xFFFFFFFF),
                        outline = Color(0xFFB3B3B3),
                        error = Color(0xFFB3261E),
                        onError = Color(0xFFFFFFFF),
                        scrim = Color(0x80000000),
                    ),
                typography = baselineTypography,
                spacing = baselineSpacing,
                shapes = baselineShapes,
                motion = baselineMotion,
                glass = baselineLightGlass,
            ),
        dark =
            DesignTokens(
                colors =
                    ColorTokens(
                        background = Color(0xFF121212),
                        onBackground = Color(0xFFEDEDED),
                        surface = Color(0xFF1E1E1E),
                        onSurface = Color(0xFFEDEDED),
                        surfaceVariant = Color(0xFF2E2E2E),
                        onSurfaceVariant = Color(0xFFB8B8B8),
                        accent = Color(0xFF8FB2F2),
                        onAccent = Color(0xFF0F2A5C),
                        outline = Color(0xFF5C5C5C),
                        error = Color(0xFFF2B8B5),
                        onError = Color(0xFF601410),
                        scrim = Color(0x80000000),
                    ),
                typography = baselineTypography,
                spacing = baselineSpacing,
                shapes = baselineShapes,
                motion = baselineMotion,
                glass = baselineDarkGlass,
            ),
    )
