package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

@Composable
internal fun RealtimeRoot(
    dependencies: SampleDependencies,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val demo = remember(dependencies, scope) { RealtimeDemo(dependencies.httpClient, scope) }
    val state by demo.state
    RealtimeScreen(state = state, url = demo.url, draft = demo.draft, onAction = demo::onAction, onBack = onBack)
}
