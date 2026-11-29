package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Single-choice segmented control; exactly one option is selected. */
@Composable
public fun SegmentedControl(
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = Tokens.colors
    Row(
        modifier =
            modifier
                .height(48.dp)
                .clip(Tokens.shapes.full)
                .background(colors.surfaceVariant)
                .border(width = 1.dp, color = colors.outline, shape = Tokens.shapes.full)
                .padding(Tokens.spacing.space1),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(Tokens.shapes.full)
                        .background(if (selected) colors.accent else Color.Transparent)
                        .rippleClickable(enabled = enabled && !selected, role = Role.RadioButton) {
                            onSelect(index)
                        }
                        .semantics { this.selected = selected },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = option,
                    style =
                        Tokens.typography.labelLarge.copy(
                            color = if (selected) colors.onAccent else colors.onSurfaceVariant,
                        ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun SegmentedControlPreview() {
    SegmentedControl(
        options = persistentListOf("Auto", "Light", "Dark"),
        selectedIndex = 0,
        onSelect = {},
    )
}
