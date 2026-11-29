package com.bksd.paging.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.LoadingView

internal const val APPEND_LOADING_TAG = "paging_append_loading"

@Composable
internal fun AppendLoadingRow(modifier: Modifier = Modifier) {
    LoadingView(modifier = modifier.fillMaxWidth().testTag(APPEND_LOADING_TAG))
}

@Preview
@Composable
private fun AppendLoadingRowPreview() {
    AppendLoadingRow()
}
