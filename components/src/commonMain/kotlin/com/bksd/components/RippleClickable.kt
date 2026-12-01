package com.bksd.components

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

private val rippleAlpha =
    RippleAlpha(
        draggedAlpha = 0.16f,
        focusedAlpha = 0.10f,
        hoveredAlpha = 0.08f,
        pressedAlpha = 0.12f,
    )

private class TokenRipple(
    private val color: Color,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        createRippleModifierNode(
            interactionSource = interactionSource,
            bounded = true,
            radius = Dp.Unspecified,
            color = ColorProducer { color },
            rippleAlpha = { rippleAlpha },
        )

    override fun equals(other: Any?): Boolean = other is TokenRipple && other.color == color

    override fun hashCode(): Int = color.hashCode()
}

@Composable
internal fun Modifier.rippleClickable(
    enabled: Boolean = true,
    role: Role? = null,
    pressScale: Boolean = false,
    onClick: () -> Unit,
): Modifier {
    val rippleColor = Tokens.colors.onSurface
    val interactions = remember { MutableInteractionSource() }
    val scaled = if (pressScale) pressScale(interactions) else this
    return scaled.clickable(
        interactionSource = interactions,
        indication = remember(rippleColor) { TokenRipple(rippleColor) },
        enabled = enabled,
        role = role,
        onClick = onClick,
    )
}

@Preview
@Composable
private fun RippleClickablePreview() {
    Box(
        modifier =
            Modifier
                .size(48.dp)
                .background(Tokens.colors.surfaceVariant)
                .rippleClickable {},
    )
}
