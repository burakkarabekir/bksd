package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.components.GlassSurface
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.Tokens

@Composable
internal fun OwnGlassSample() {
    val theme = Tokens.glass
    val own =
        remember(theme) {
            GlassTokens(
                tint = Color(0x9933AADD),
                blurRadius = 32.dp,
                edgeHighlight = theme.edgeHighlight,
                edgeShade = theme.edgeShade,
            )
        }
    GlassSurface(glass = own) {
        BasicText(
            text = "Glass surface with its own tokens",
            style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurface),
            modifier = Modifier.padding(Tokens.spacing.space4),
        )
    }
}

@Preview
@Composable
private fun OwnGlassSamplePreview() {
    OwnGlassSample()
}
