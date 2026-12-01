package com.bksd.navigation.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.navigation.Navigator
import com.bksd.navigation.Tab

private const val SELECTION_ALPHA = 0.1f

@Composable
internal fun TabBarItems(
    navigator: Navigator,
    width: Dp,
    label: (Tab) -> String,
    modifier: Modifier = Modifier,
    icon: @Composable (tab: Tab, tint: Color) -> Unit,
) {
    val inset = Tokens.spacing.space1
    val tabs = navigator.tabs
    val itemWidth = (width - inset * 2) / tabs.size.coerceAtLeast(1)
    val selectedIndex = tabs.indexOf(navigator.selectedTab).coerceAtLeast(0)
    val indicatorLeft = animateDpAsState(itemWidth * selectedIndex, Tokens.motion.defaultSpatial.spec())
    Box(modifier = modifier.width(width).fillMaxHeight().padding(inset)) {
        Box(
            modifier =
                Modifier
                    .offset { IntOffset(indicatorLeft.value.roundToPx(), 0) }
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(Tokens.shapes.full)
                    .background(Tokens.colors.onSurface.copy(alpha = SELECTION_ALPHA)),
        )
        Row(modifier = Modifier.fillMaxHeight().selectableGroup()) {
            tabs.forEach { tab ->
                TabBarItem(
                    label = label(tab),
                    selected = tab == navigator.selectedTab,
                    onClick = { navigator.selectTab(tab) },
                    modifier = Modifier.width(itemWidth).fillMaxHeight(),
                ) { tint -> icon(tab, tint) }
            }
        }
    }
}

@Preview
@Composable
private fun TabBarItemsPreview() {
    TabBarItems(navigator = remember { PreviewNavigator() }, width = 320.dp, label = { tab -> tab.id }) { tab, tint ->
        BasicText(text = tab.id.take(1), style = Tokens.typography.titleMedium.copy(color = tint))
    }
}
