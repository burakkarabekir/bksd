package com.bksd.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll

public enum class BarScrollMode { ExpandOnScrollUp, ExpandAtTop }

@Stable
public class BarScrollState internal constructor(
    private val collapseDistancePx: Float,
    private val mode: BarScrollMode,
    initialOffsetPx: Float = 0f,
) {
    internal var offsetPx by mutableFloatStateOf(initialOffsetPx)
        private set

    public val collapsedFraction: Float
        get() = if (collapseDistancePx <= 0f) 0f else (offsetPx / collapseDistancePx).coerceIn(0f, 1f)

    public fun expand() {
        offsetPx = 0f
    }

    internal val connection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val moved = offsetPx - consumed.y
                offsetPx =
                    when (mode) {
                        BarScrollMode.ExpandOnScrollUp -> moved.coerceIn(0f, collapseDistancePx)
                        BarScrollMode.ExpandAtTop -> if (available.y > 0f) 0f else moved.coerceAtLeast(0f)
                    }
                return Offset.Zero
            }
        }
}

public fun Modifier.barScroll(state: BarScrollState): Modifier = nestedScroll(state.connection)
