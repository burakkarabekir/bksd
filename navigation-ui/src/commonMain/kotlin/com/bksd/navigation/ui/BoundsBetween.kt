package com.bksd.navigation.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.width

internal fun Modifier.boundsBetween(
    start: DpRect,
    end: DpRect,
    progress: () -> Float,
): Modifier =
    layout { measurable, _ ->
        val fraction = progress()
        val width = lerp(start.width, end.width, fraction).roundToPx().coerceAtLeast(0)
        val height = lerp(start.height, end.height, fraction).roundToPx().coerceAtLeast(0)
        val left = lerp(start.left, end.left, fraction).roundToPx()
        val top = lerp(start.top, end.top, fraction).roundToPx()
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(width, height) { placeable.place(left, top) }
    }
