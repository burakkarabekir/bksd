package com.bksd.design.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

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
