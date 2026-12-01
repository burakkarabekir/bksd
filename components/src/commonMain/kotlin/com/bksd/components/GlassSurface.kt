package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
public fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = Tokens.shapes.full,
    backdrop: GlassBackdropState? = LocalGlassBackdrop.current,
    rim: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = Tokens.glass
    val behind = Tokens.colors.background
    val rimBrush = remember(glass) { Brush.verticalGradient(listOf(glass.edgeHighlight, glass.edgeShade)) }
    val edge = if (rim) Modifier.border(width = 1.dp, brush = rimBrush, shape = shape) else Modifier
    val fill =
        if (backdrop == null) {
            Modifier.background(glass.tint)
        } else {
            val style =
                remember(glass, behind) {
                    HazeStyle(
                        backgroundColor = behind,
                        tint = HazeTint(glass.tint),
                        blurRadius = glass.blurRadius,
                        noiseFactor = 0f,
                    )
                }
            Modifier.hazeEffect(state = backdrop.haze, style = style)
        }
    Box(
        modifier = modifier.clip(shape).then(fill).then(edge),
        content = content,
    )
}

@Preview
@Composable
private fun GlassSurfacePreview() {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        BasicText(text = "Glass", modifier = Modifier.padding(Tokens.spacing.space4))
    }
}
