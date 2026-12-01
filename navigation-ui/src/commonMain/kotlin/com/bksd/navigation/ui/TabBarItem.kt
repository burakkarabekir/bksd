package com.bksd.navigation.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

private const val PRESSED_SCALE = 0.92f

@Composable
internal fun TabBarItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (tint: Color) -> Unit,
) {
    val colors = Tokens.colors
    val motion = Tokens.motion
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, motion.fastSpatial.spec())
    val tint by animateColorAsState(
        if (selected) colors.accent else colors.onSurfaceVariant,
        motion.defaultEffects.spec(),
    )
    Column(
        modifier =
            modifier
                .selectable(
                    selected = selected,
                    interactionSource = interactions,
                    indication = null,
                    role = Role.Tab,
                    onClick = onClick,
                ).graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.size(Tokens.spacing.space6), contentAlignment = Alignment.Center) { icon(tint) }
        BasicText(
            text = label,
            style = Tokens.typography.labelSmall.copy(color = tint),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun TabBarItemPreview() {
    TabBarItem(label = "Home", selected = true, onClick = {}) { tint ->
        BasicText(text = "H", style = Tokens.typography.titleMedium.copy(color = tint))
    }
}
