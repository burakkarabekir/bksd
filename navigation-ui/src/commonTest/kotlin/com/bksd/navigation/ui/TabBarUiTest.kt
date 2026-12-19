package com.bksd.navigation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.bksd.components.barScroll
import com.bksd.components.rememberBarScrollState
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TabBarUiTest {
    private fun ComposeUiTest.scrollableShell(rows: Int) {
        setContent {
            val scroll = rememberBarScrollState()
            Box(modifier = Modifier.fillMaxSize().barScroll(scroll)) {
                LazyColumn(modifier = Modifier.fillMaxSize().testTag("list")) {
                    items(rows) { index ->
                        BasicText(text = "row $index", modifier = Modifier.fillMaxWidth().height(48.dp))
                    }
                }
                TabBar(
                    navigator = remember { PreviewNavigator() },
                    label = { tab -> "${tab.id} tab" },
                    modifier = Modifier.align(Alignment.BottomCenter),
                    scrollState = scroll,
                    accessory = { BasicText(text = "accessory") },
                    trailingAction = { BasicText(text = "action") },
                ) { _, _ -> }
            }
        }
    }

    private fun ComposeUiTest.tabLabelsShown(): Boolean =
        onAllNodesWithText("home tab").fetchSemanticsNodes().isNotEmpty()

    @Test
    fun `expanded bar shows every tab the accessory and the action`() =
        runComposeUiTest {
            scrollableShell(rows = 100)
            onNodeWithText("home tab").assertIsDisplayed()
            onNodeWithText("settings tab").assertIsDisplayed()
            onNodeWithText("accessory").assertIsDisplayed()
            onNodeWithText("action").assertIsDisplayed()
        }

    @Test
    fun `scrolling down minimizes to the selected tab and tapping it expands`() =
        runComposeUiTest {
            scrollableShell(rows = 100)
            onNodeWithTag("list").performTouchInput { swipeUp() }
            waitUntil(timeoutMillis = 5_000) { !tabLabelsShown() }
            onNodeWithText("accessory").assertIsDisplayed()
            onNodeWithText("action").assertIsDisplayed()
            onNodeWithContentDescription("home tab").performClick()
            waitUntil(timeoutMillis = 5_000) { tabLabelsShown() }
        }

    @Test
    fun `content that cannot scroll never minimizes the bar`() =
        runComposeUiTest {
            scrollableShell(rows = 2)
            onNodeWithTag("list").performTouchInput { swipeUp() }
            waitForIdle()
            onNodeWithText("home tab").assertIsDisplayed()
        }
}
