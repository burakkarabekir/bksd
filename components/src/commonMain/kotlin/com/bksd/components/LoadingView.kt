package com.bksd.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

/** Indeterminate loading indicator, centered. */
@Composable
public fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(Tokens.spacing.space6),
        contentAlignment = Alignment.Center,
    ) {
        LoadingArc(color = Tokens.colors.accent, size = 32.dp, strokeWidth = 3.dp)
    }
}

@Preview
@Composable
private fun LoadingViewPreview() {
    LoadingView()
}
