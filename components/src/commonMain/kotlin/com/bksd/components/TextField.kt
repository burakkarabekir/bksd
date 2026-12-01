package com.bksd.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/**
 * Single-line token-styled input with hoisted state. Error text renders with
 * the error role and is announced with the field; password mode masks input.
 */
@Composable
public fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    password: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
) {
    val colors = Tokens.colors
    val motion = Tokens.motion
    val hasError = errorText != null
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        when {
            hasError -> colors.error
            focused -> colors.accent
            else -> colors.outline
        },
        motion.defaultEffects.spec(),
    )
    val labelColor by animateColorAsState(
        when {
            hasError -> colors.error
            focused -> colors.accent
            else -> colors.onSurfaceVariant
        },
        motion.defaultEffects.spec(),
    )
    Column(modifier = modifier) {
        if (label != null) {
            BasicText(
                text = label,
                style = Tokens.typography.labelMedium.copy(color = labelColor),
            )
            Spacer(modifier = Modifier.height(Tokens.spacing.space1))
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(Tokens.shapes.small)
                    .background(colors.surface)
                    .border(
                        width = 1.dp,
                        color = borderColor,
                        shape = Tokens.shapes.small,
                    ).padding(horizontal = Tokens.spacing.space3, vertical = Tokens.spacing.space2),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics { if (errorText != null) error(errorText) },
                enabled = enabled,
                singleLine = singleLine,
                interactionSource = interactions,
                visualTransformation =
                    if (password) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = Tokens.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.accent),
            )
            if (value.isEmpty() && placeholder != null) {
                BasicText(
                    text = placeholder,
                    style = Tokens.typography.bodyLarge.copy(color = colors.onSurfaceVariant),
                )
            }
        }
        AnimatedContent(
            targetState = errorText,
            transitionSpec = {
                fadeIn(motion.defaultEffects.spec()) togetherWith fadeOut(motion.defaultEffects.spec()) using
                    SizeTransform(clip = false) { _, _ -> motion.defaultSpatial.spec() }
            },
        ) { shownError ->
            if (shownError != null) {
                BasicText(
                    text = shownError,
                    style = Tokens.typography.bodySmall.copy(color = colors.error),
                    modifier = Modifier.padding(top = Tokens.spacing.space1),
                )
            }
        }
    }
}

@Preview
@Composable
private fun TextFieldPreview() {
    var value by remember { mutableStateOf("") }
    Column {
        TextField(
            value = value,
            onValueChange = { value = it },
            label = "Email",
            placeholder = "you@example.com",
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = "secret",
            onValueChange = {},
            label = "Password",
            password = true,
            errorText = "Too short",
        )
    }
}
