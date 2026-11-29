package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

/** Screen scaffold: top bar, content and a snackbar host over the background role. */
@Composable
public fun Screen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(Tokens.colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            topBar?.invoke()
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            snackbarHost?.invoke()
        }
    }
}

@Preview
@Composable
private fun ScreenPreview() {
    Screen(topBar = { TopBar(title = "Title") }) {
        BasicText(text = "Content")
    }
}
