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

@Stable
public class BarScrollState internal constructor(
    private val collapseDistancePx: Float,
) {
    private var offsetPx by mutableFloatStateOf(0f)

    public val collapsedFraction: Float
        get() = if (collapseDistancePx <= 0f) 0f else offsetPx / collapseDistancePx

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
                offsetPx = (offsetPx - consumed.y).coerceIn(0f, collapseDistancePx)
                return Offset.Zero
            }
        }
}

public fun Modifier.barScroll(state: BarScrollState): Modifier = nestedScroll(state.connection)
