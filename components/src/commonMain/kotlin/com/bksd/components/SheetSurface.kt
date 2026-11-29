package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/**
 * Token-styled bottom-sheet visual: shape, surface and a drag handle. Hosting,
 * scrims and gestures arrive with navigation-ui.
 */
@Composable
public fun SheetSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(Tokens.shapes.large)
                .background(Tokens.colors.surface)
                .padding(Tokens.spacing.space4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .width(32.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(Tokens.shapes.full)
                    .background(Tokens.colors.outline),
        )
        Box(modifier = Modifier.fillMaxWidth().padding(top = Tokens.spacing.space3)) {
            content()
        }
    }
}

@Preview
@Composable
private fun SheetSurfacePreview() {
    SheetSurface {
        BasicText(text = "Sheet content")
    }
}
