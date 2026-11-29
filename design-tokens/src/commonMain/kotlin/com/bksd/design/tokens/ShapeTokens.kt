package com.bksd.design.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape

/** Corner shapes from none to a fully rounded pill. */
@Immutable
public class ShapeTokens(
    public val none: Shape,
    public val small: Shape,
    public val medium: Shape,
    public val large: Shape,
    public val full: Shape,
)
