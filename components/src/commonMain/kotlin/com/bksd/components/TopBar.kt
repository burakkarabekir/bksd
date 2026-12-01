package com.bksd.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

private const val LARGE_TITLE_FADE_SPEED = 2f

/**
 * Screen header: title with optional navigation and action slots, extending under the status
 * bar. Its glass background is solid without a [scrollState] and otherwise fades in as the
 * state collapses. With [largeTitle] a second, larger title sits under the row and slides away
 * as the state collapses while the row's title fades in. The bar always reports its expanded
 * height.
 */
@Composable
public fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    largeTitle: Boolean = false,
    scrollState: BarScrollState? = null,
) {
    val spacing = Tokens.spacing
    val rowHeight = spacing.space7 * 2
    val largeHeight = if (largeTitle) rowHeight else 0.dp
    val topInset =
        LocalScreenPadding.current?.calculateTopPadding()
            ?: WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val restingFraction = if (largeTitle) 0f else 1f
    val collapsed = { scrollState?.collapsedFraction ?: restingFraction }

    Box(modifier = modifier.fillMaxWidth().height(topInset + rowHeight + largeHeight)) {
        GlassSurface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val height = (topInset + rowHeight + largeHeight * (1f - collapsed())).roundToPx()
                        val placeable = measurable.measure(Constraints.fixed(constraints.maxWidth, height))
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    }.graphicsLayer { alpha = collapsed() },
            shape = Tokens.shapes.none,
            rim = false,
        ) {}
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = topInset)
                    .height(rowHeight)
                    .padding(horizontal = spacing.space2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.space2),
        ) {
            navigation?.invoke()
            BasicText(
                text = title,
                style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onSurface),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(horizontal = spacing.space2)
                        .then(
                            if (largeTitle) {
                                Modifier.graphicsLayer { alpha = collapsed() }.clearAndSetSemantics { }
                            } else {
                                Modifier.semantics { heading() }
                            },
                        ),
            )
            actions?.invoke()
        }
        if (largeTitle) {
            BasicText(
                text = title,
                style = Tokens.typography.headlineLarge.copy(color = Tokens.colors.onBackground),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier
                        .padding(top = topInset + rowHeight)
                        .height(largeHeight)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.space4)
                        .wrapContentHeight(Alignment.CenterVertically)
                        .graphicsLayer {
                            val fraction = collapsed()
                            translationY = -largeHeight.toPx() * fraction
                            alpha = (1f - fraction * LARGE_TITLE_FADE_SPEED).coerceIn(0f, 1f)
                        }.semantics { heading() },
            )
        }
    }
}

@Preview
@Composable
private fun TopBarPreview() {
    TopBar(title = "Catalog", largeTitle = true)
}
