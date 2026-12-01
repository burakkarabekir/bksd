package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bksd.design.tokens.Tokens

private enum class ScreenSlot { TopBar, BottomBar, Content, SnackbarHost }

/**
 * Screen scaffold over the background role. Content fills the whole screen and draws under
 * the bars; it receives the padding that keeps it clear of them (a bar's height, or the
 * system bar inset where there is no bar), also published as [LocalScreenPadding]. A screen
 * nested inside another keeps the outer screen's padding on the edges it has no bar for. A top
 * bar is placed at the very top and pads itself for the status bar, as [TopBar] does.
 * Bars read the content behind them as their [LocalGlassBackdrop].
 */
@Composable
public fun Screen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val inherited = LocalScreenPadding.current
    val base = inherited ?: WindowInsets.safeDrawing.asPaddingValues()
    val baseTop = base.calculateTopPadding()
    val baseBottom = base.calculateBottomPadding()
    val outerBottom = inherited?.calculateBottomPadding() ?: Dp.Hairline
    val backdrop = rememberGlassBackdropState()

    val background = Tokens.colors.background

    SubcomposeLayout(modifier = modifier.fillMaxSize()) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val topBars =
            subcompose(ScreenSlot.TopBar) {
                CompositionLocalProvider(LocalGlassBackdrop provides backdrop) { topBar?.invoke() }
            }.map { it.measure(loose) }
        val bottomBars =
            subcompose(ScreenSlot.BottomBar) {
                CompositionLocalProvider(LocalGlassBackdrop provides backdrop) { bottomBar?.invoke() }
            }.map { it.measure(loose) }
        val topBarHeight = topBars.maxOfOrNull { it.height } ?: 0
        val bottomBarHeight = bottomBars.maxOfOrNull { it.height } ?: 0
        val top = if (topBar != null) topBarHeight.toDp() else baseTop
        val bottom = if (bottomBar != null) outerBottom + bottomBarHeight.toDp() else baseBottom
        val padding = PaddingValues(top = top, bottom = bottom)

        val body =
            subcompose(ScreenSlot.Content) {
                CompositionLocalProvider(LocalScreenPadding provides padding) {
                    Box(
                        modifier = Modifier.fillMaxSize().glassBackdrop(backdrop).background(background),
                    ) { content(padding) }
                }
            }.map { it.measure(constraints) }
        val snackbars = subcompose(ScreenSlot.SnackbarHost) { snackbarHost?.invoke() }.map { it.measure(loose) }

        val width = constraints.maxWidth
        val height = constraints.maxHeight
        layout(width, height) {
            body.forEach { it.place(0, 0) }
            topBars.forEach { it.place(0, 0) }
            bottomBars.forEach { it.place(0, height - outerBottom.roundToPx() - it.height) }
            snackbars.forEach { it.place((width - it.width) / 2, height - bottom.roundToPx() - it.height) }
        }
    }
}

@Preview
@Composable
private fun ScreenPreview() {
    Screen(topBar = { TopBar(title = "Title") }) { padding ->
        BasicText(text = "Content", modifier = Modifier.padding(padding))
    }
}
