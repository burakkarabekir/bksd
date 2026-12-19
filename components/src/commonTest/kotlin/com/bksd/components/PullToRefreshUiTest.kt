package com.bksd.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PullToRefreshUiTest {
    @Test
    fun `release past threshold fires refresh exactly once`() =
        runComposeUiTest {
            var refreshes = 0
            setContent {
                var refreshing by remember { mutableStateOf(false) }
                PullToRefreshBox(
                    refreshing = refreshing,
                    onRefresh = {
                        refreshes++
                        refreshing = true
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize().testTag("list")) {
                        items(items = List(30) { "Row $it" }) { row ->
                            ListItem(headline = row)
                        }
                    }
                }
            }
            onNodeWithTag("list").performTouchInput { swipeDown() }
            waitForIdle()
            assertThat(refreshes).isEqualTo(1)

            onNodeWithTag("list").performTouchInput { swipeDown() }
            waitForIdle()
            assertThat(refreshes).isEqualTo(1)
        }

    @Test
    fun `short pull cancels without refreshing`() =
        runComposeUiTest {
            var refreshes = 0
            setContent {
                PullToRefreshBox(
                    refreshing = false,
                    onRefresh = { refreshes++ },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize().testTag("list")) {
                        items(items = List(30) { "Row $it" }) { row ->
                            ListItem(headline = row)
                        }
                    }
                }
            }
            onNodeWithTag("list").performTouchInput {
                swipeDown(startY = top + 10f, endY = top + 40f)
            }
            waitForIdle()
            assertThat(refreshes).isEqualTo(0)
        }
}
