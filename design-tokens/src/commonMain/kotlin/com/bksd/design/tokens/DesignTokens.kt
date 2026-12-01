package com.bksd.design.tokens

import androidx.compose.runtime.Immutable

/** One complete, resolved token set for a single mode. */
@Immutable
public class DesignTokens(
    public val colors: ColorTokens,
    public val typography: TypographyTokens,
    public val spacing: SpacingTokens,
    public val shapes: ShapeTokens,
    public val motion: MotionTokens,
    public val glass: GlassTokens,
)
