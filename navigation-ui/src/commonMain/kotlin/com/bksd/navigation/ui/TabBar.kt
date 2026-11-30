package com.bksd.navigation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.navigation.Navigator
import com.bksd.navigation.Tab

/** A token-styled bar with one accessible item per tab of [navigator]; [label] names each tab. */
@Composable
public fun TabBar(
    navigator: Navigator,
    label: (Tab) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = Tokens.colors
    Column(modifier = modifier.fillMaxWidth().background(colors.surface)) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
        Row(modifier = Modifier.fillMaxWidth().navigationBarsPadding().selectableGroup()) {
            navigator.tabs.forEach { tab ->
                val selected = tab == navigator.selectedTab
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .selectable(selected = selected, role = Role.Tab, onClick = { navigator.selectTab(tab) }),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = label(tab),
                        style =
                            Tokens.typography.labelLarge.copy(
                                color = if (selected) colors.accent else colors.onSurfaceVariant,
                            ),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TabBarPreview() {
    TabBar(navigator = remember { PreviewNavigator() }, label = { tab -> tab.id })
}
