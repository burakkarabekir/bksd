package com.bksd.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LoadingIndicatorUiTest {
    @Test
    fun `platform style resolves to a drawn style and explicit styles stay`() {
        assertThat(LoadingIndicatorStyle.Platform.resolved()).isNotEqualTo(LoadingIndicatorStyle.Platform)
        assertThat(LoadingIndicatorStyle.Arc.resolved()).isEqualTo(LoadingIndicatorStyle.Arc)
        assertThat(LoadingIndicatorStyle.Ticks.resolved()).isEqualTo(LoadingIndicatorStyle.Ticks)
    }

    @Test
    fun `every style is announced as indeterminate progress`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                LoadingIndicator(style = LoadingIndicatorStyle.Arc)
                LoadingIndicator(style = LoadingIndicatorStyle.Ticks)
                LoadingIndicator()
            }
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(3)
        }

    @Test
    fun `loading views follow the style provided through the composition`() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                CompositionLocalProvider(LocalLoadingIndicatorStyle provides LoadingIndicatorStyle.Ticks) {
                    LoadingView()
                    Button(text = "Save", onClick = {}, loading = true)
                }
            }
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(2)
        }
}
