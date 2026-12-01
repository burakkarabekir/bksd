package com.bksd.navigation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.bksd.components.BarScrollState
import com.bksd.components.GlassSurface
import com.bksd.design.tokens.Tokens
import com.bksd.navigation.Navigator
import com.bksd.navigation.Tab

/**
 * A floating glass bar with one accessible item per tab of [navigator]; [label] names each
 * tab and [icon] draws it in the given tint. With a [scrollState], scrolling content down
 * minimizes the bar to the selected tab's icon, with [accessory] inline beside it and
 * [trailingAction] at the end; scrolling up, tapping the icon or changing tab or route
 * restores it. Expanded, [accessory] sits above the bar and [trailingAction] beside it.
 */
@Composable
public fun TabBar(
    navigator: Navigator,
    label: (Tab) -> String,
    modifier: Modifier = Modifier,
    scrollState: BarScrollState? = null,
    accessory: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    icon: @Composable (tab: Tab, tint: Color) -> Unit,
) {
    val spacing = Tokens.spacing
    val barHeight = spacing.space8 * 2
    val accessoryHeight = spacing.space7 * 2
    val minimizedSize = spacing.space6 * 2
    val gap = spacing.space2
    val totalHeight = if (accessory != null) barHeight + gap + accessoryHeight else barHeight

    var minimized by remember { mutableStateOf(false) }
    if (scrollState != null) {
        LaunchedEffect(scrollState) {
            snapshotFlow { scrollState.collapsedFraction }.collect { fraction ->
                if (fraction >= 1f) {
                    minimized = true
                } else if (fraction <= 0f) {
                    minimized = false
                }
            }
        }
        LaunchedEffect(scrollState, navigator.selectedTab, navigator.backStack.size) { scrollState.expand() }
    }
    val progress = animateFloatAsState(if (minimized) 1f else 0f, Tokens.motion.defaultSpatial.spec())
    val selectedTab = navigator.selectedTab

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = spacing.space4, vertical = spacing.space2)
                .height(totalHeight),
    ) {
        val width = maxWidth
        val barTop = totalHeight - barHeight
        val minimizedTop = totalHeight - minimizedSize
        val actionSpace = if (trailingAction != null) barHeight + gap else 0.dp
        val minimizedActionSpace = if (trailingAction != null) minimizedSize + gap else 0.dp
        val tabsWidth = width - actionSpace

        if (accessory != null) {
            GlassSurface(
                modifier =
                    Modifier.boundsBetween(
                        start = DpRect(DpOffset(0.dp, 0.dp), DpSize(width, accessoryHeight)),
                        end =
                            DpRect(
                                DpOffset(minimizedSize + gap, minimizedTop),
                                DpSize(width - minimizedSize - gap - minimizedActionSpace, minimizedSize),
                            ),
                        progress = { progress.value },
                    ),
            ) { accessory() }
        }

        GlassSurface(
            modifier =
                Modifier.boundsBetween(
                    start = DpRect(DpOffset(0.dp, barTop), DpSize(tabsWidth, barHeight)),
                    end = DpRect(DpOffset(0.dp, minimizedTop), DpSize(minimizedSize, minimizedSize)),
                    progress = { progress.value },
                ),
        ) {
            TabBarItems(
                navigator = navigator,
                width = tabsWidth,
                label = label,
                modifier =
                    Modifier
                        .wrapContentWidth(align = Alignment.Start, unbounded = true)
                        .graphicsLayer { alpha = 1f - progress.value.coerceIn(0f, 1f) }
                        .then(if (minimized) Modifier.clearAndSetSemantics { } else Modifier),
                icon = icon,
            )
            if (minimized && selectedTab != null) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { scrollState?.expand() },
                            ).semantics { contentDescription = label(selectedTab) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(spacing.space6), contentAlignment = Alignment.Center) {
                        icon(selectedTab, Tokens.colors.accent)
                    }
                }
            }
        }

        if (trailingAction != null) {
            GlassSurface(
                modifier =
                    Modifier.boundsBetween(
                        start = DpRect(DpOffset(width - barHeight, barTop), DpSize(barHeight, barHeight)),
                        end =
                            DpRect(
                                DpOffset(width - minimizedSize, minimizedTop),
                                DpSize(minimizedSize, minimizedSize),
                            ),
                        progress = { progress.value },
                    ),
            ) { trailingAction() }
        }
    }
}

@Preview
@Composable
private fun TabBarPreview() {
    TabBar(
        navigator = remember { PreviewNavigator() },
        label = { tab -> tab.id },
        trailingAction = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { BasicText(text = "S") }
        },
    ) { tab, tint ->
        BasicText(text = tab.id.take(1), style = Tokens.typography.titleMedium.copy(color = tint))
    }
}
