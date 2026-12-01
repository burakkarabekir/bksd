package com.bksd.design.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Immutable
public class GlassTokens(
    public val tint: Color,
    public val blurRadius: Dp,
    public val edgeHighlight: Color,
    public val edgeShade: Color,
)
