package com.bksd.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OverlayScaffoldUiTest {
    @Test
    fun `content padding matches the bars`() =
        runComposeUiTest {
            var padding: PaddingValues? = null
            setContent {
                Screen(
                    topBar = { Box(modifier = Modifier.fillMaxWidth().height(40.dp)) },
                    bottomBar = { Box(modifier = Modifier.fillMaxWidth().height(70.dp)) },
                ) { screenPadding ->
                    padding = screenPadding
                    BasicText(text = "Content")
                }
            }
            onNodeWithText("Content").assertIsDisplayed()
            assertThat(padding?.calculateTopPadding()).isEqualTo(40.dp)
            assertThat(padding?.calculateBottomPadding()).isEqualTo(70.dp)
        }

    @Test
    fun `a nested screen keeps the outer bar padding and adds its own bar`() =
        runComposeUiTest {
            var inner: PaddingValues? = null
            setContent {
                Screen(bottomBar = { Box(modifier = Modifier.fillMaxWidth().height(70.dp)) }) { _ ->
                    Screen(topBar = { Box(modifier = Modifier.fillMaxWidth().height(40.dp)) }) { screenPadding ->
                        inner = screenPadding
                    }
                }
            }
            waitForIdle()
            assertThat(inner?.calculateTopPadding()).isEqualTo(40.dp)
            assertThat(inner?.calculateBottomPadding()).isEqualTo(70.dp)
        }

    @Test
    fun `bar scroll state follows consumed scroll only`() =
        runComposeUiTest {
            var state: BarScrollState? = null
            setContent { state = rememberBarScrollState(collapseDistance = 100.dp) }
            waitForIdle()
            val bar = checkNotNull(state)
            val limit = density.run { 100.dp.toPx() }

            bar.connection.onPostScroll(Offset.Zero, Offset(0f, -limit), NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(0f)

            bar.connection.onPostScroll(Offset(0f, -limit / 2), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(0.5f)

            bar.connection.onPostScroll(Offset(0f, -limit * 3), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(1f)

            bar.connection.onPostScroll(Offset(0f, limit), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(0f)

            bar.connection.onPostScroll(Offset(0f, -limit), Offset.Zero, NestedScrollSource.UserInput)
            bar.expand()
            assertThat(bar.collapsedFraction).isEqualTo(0f)
        }

    @Test
    fun `expand at top mode stays collapsed until the content is back at the top`() =
        runComposeUiTest {
            var state: BarScrollState? = null
            setContent { state = rememberBarScrollState(mode = BarScrollMode.ExpandAtTop, collapseDistance = 100.dp) }
            waitForIdle()
            val bar = checkNotNull(state)
            val limit = density.run { 100.dp.toPx() }

            bar.connection.onPostScroll(Offset(0f, -limit * 5), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(1f)

            bar.connection.onPostScroll(Offset(0f, limit * 2), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(1f)

            bar.connection.onPostScroll(Offset(0f, limit * 2.5f), Offset.Zero, NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(0.5f)

            bar.connection.onPostScroll(Offset(0f, -limit * 3), Offset.Zero, NestedScrollSource.UserInput)
            bar.connection.onPostScroll(Offset.Zero, Offset(0f, 10f), NestedScrollSource.UserInput)
            assertThat(bar.collapsedFraction).isEqualTo(0f)
        }

    @Test
    fun `large title top bar exposes one heading`() =
        runComposeUiTest {
            setContent { TopBar(title = "Inbox", largeTitle = true) }
            onNodeWithText("Inbox").assertIsDisplayed()
        }
}
