package com.bksd.navigation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.bksd.components.LocalScreenPadding
import com.bksd.design.tokens.Tokens
import kotlin.math.roundToInt

internal const val SHEET_SCRIM_TAG = "bksd_sheet_scrim"

@Composable
internal fun SheetContainer(
    state: SheetState,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val motion = Tokens.motion
    val bottomClearance =
        LocalScreenPadding.current?.calculateBottomPadding()
            ?: WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LaunchedEffect(state) { state.show(motion) }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = true,
        onBackCompleted = onDismiss,
    )
    val draggableState = rememberDraggableState { delta -> state.dragBy(delta) }
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .testTag(SHEET_SCRIM_TAG)
                    .graphicsLayer { alpha = state.visibleFraction }
                    .background(Tokens.colors.scrim)
                    .clickable(interactionSource = null, indication = null, onClick = onDismiss),
        )
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { state.height = it.height }
                    .offset { IntOffset(x = 0, y = state.offset.roundToInt()) }
                    .draggable(
                        state = draggableState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity ->
                            if (state.shouldDismiss(velocity)) onDismiss() else state.settle(motion)
                        },
                    ).clip(Tokens.shapes.large)
                    .background(Tokens.colors.surface)
                    .padding(bottom = bottomClearance)
                    .padding(Tokens.spacing.space4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = 32.dp, height = 4.dp)
                        .clip(Tokens.shapes.full)
                        .background(Tokens.colors.outline),
            )
            CompositionLocalProvider(LocalSharedTransitionScope provides null) {
                Box(modifier = Modifier.padding(top = Tokens.spacing.space3)) { content() }
            }
        }
    }
}

@Preview
@Composable
private fun SheetContainerPreview() {
    SheetContainer(state = remember { SheetState() }, onDismiss = {}) {
        BasicText(text = "Sheet content")
    }
}
