package com.bksd.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

public enum class ButtonStyle { Primary, Secondary, Ghost }

/**
 * Action button. Ignores clicks while disabled or loading; loading replaces
 * the label with an indeterminate indicator.
 */
@Composable
public fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val colors = Tokens.colors
    val effects = Tokens.motion.defaultEffects
    val targetBackground =
        when (style) {
            ButtonStyle.Primary -> colors.accent
            ButtonStyle.Secondary -> colors.surfaceVariant
            ButtonStyle.Ghost -> Color.Transparent
        }
    val targetContentColor =
        when (style) {
            ButtonStyle.Primary -> colors.onAccent
            ButtonStyle.Secondary -> colors.onSurfaceVariant
            ButtonStyle.Ghost -> colors.accent
        }.let { if (enabled) it else it.copy(alpha = 0.38f) }
    val background by animateColorAsState(targetBackground, effects.spec())
    val contentColor by animateColorAsState(targetContentColor, effects.spec())
    val shape = Tokens.shapes.medium
    val borderModifier =
        if (style == ButtonStyle.Secondary) {
            Modifier.border(width = 1.dp, color = colors.outline, shape = shape)
        } else {
            Modifier
        }
    Row(
        modifier =
            modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(shape)
                .background(background)
                .then(borderModifier)
                .rippleClickable(
                    enabled = enabled && !loading,
                    role = Role.Button,
                    pressScale = true,
                    onClick = onClick,
                ).padding(horizontal = Tokens.spacing.space4, vertical = Tokens.spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (loading) {
            LoadingIndicator(color = contentColor)
        } else {
            BasicText(text = text, style = Tokens.typography.labelLarge.copy(color = contentColor))
        }
    }
}

@Preview
@Composable
private fun ButtonPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(text = "Primary", onClick = {})
        Button(text = "Secondary", onClick = {}, style = ButtonStyle.Secondary)
        Button(text = "Ghost", onClick = {}, style = ButtonStyle.Ghost)
        Button(text = "Disabled", onClick = {}, enabled = false)
        Button(text = "Loading", onClick = {}, loading = true)
    }
}
