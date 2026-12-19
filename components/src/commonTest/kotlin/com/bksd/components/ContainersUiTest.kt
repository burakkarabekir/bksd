package com.bksd.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ContainersUiTest {
    @Test
    fun `alert dialog confirm and dismiss fire`() =
        runComposeUiTest {
            var confirmed = false
            var dismissed = false
            setContent {
                AlertDialog(
                    title = "Delete?",
                    message = "This cannot be undone.",
                    confirmLabel = "Delete",
                    onConfirm = { confirmed = true },
                    onDismissRequest = {},
                    dismissLabel = "Cancel",
                    onDismiss = { dismissed = true },
                )
            }
            onNodeWithText("Delete").performClick()
            onNodeWithText("Cancel").performClick()
            assertThat(confirmed).isTrue()
            assertThat(dismissed).isTrue()
        }

    @Test
    fun `scaffold places top bar content and snackbar host`() =
        runComposeUiTest {
            setContent {
                Screen(
                    topBar = { TopBar(title = "Title") },
                    snackbarHost = { BasicText(text = "Host") },
                ) { _ ->
                    BasicText(text = "Content")
                }
            }
            onNodeWithText("Title").assertExists()
            onNodeWithText("Content").assertExists()
            onNodeWithText("Host").assertExists()
        }

    @Test
    fun `error view action fires and defaults to retry label`() =
        runComposeUiTest {
            var retried = false
            setContent {
                ErrorView(title = "Failed", onAction = { retried = true })
            }
            onNodeWithText("Retry").performClick()
            assertThat(retried).isTrue()
        }

    @Test
    fun `snackbar shows then replaces and dismisses via action`() =
        runComposeUiTest {
            val state = SnackbarHostState()
            var undone = false
            setContent {
                SnackbarHost(state = state)
            }
            state.show("First")
            waitForIdle()
            onNodeWithText("First").assertExists()

            state.show("Second", actionLabel = "Undo", onAction = { undone = true })
            waitForIdle()
            onNodeWithText("First").assertDoesNotExist()
            onNodeWithText("Second").assertExists()

            onNodeWithText("Undo").performClick()
            waitForIdle()
            assertThat(undone).isTrue()
            onNodeWithText("Second").assertDoesNotExist()
        }

    @Test
    fun `snackbar auto-dismisses after the display duration`() =
        runComposeUiTest {
            val state = SnackbarHostState()
            setContent {
                SnackbarHost(state = state, displayMillis = 1_000)
            }
            state.show("Transient")
            waitForIdle()
            onNodeWithText("Transient").assertExists()

            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            onNodeWithText("Transient").assertDoesNotExist()
        }

    @Test
    fun `card renders content and handles clicks`() =
        runComposeUiTest {
            var clicks = 0
            setContent {
                Card(onClick = { clicks++ }) {
                    BasicText(text = "Card body")
                }
            }
            onNodeWithText("Card body").performClick()
            assertThat(clicks).isEqualTo(1)
        }

    @Test
    fun `dialog content acts without a window`() =
        runComposeUiTest {
            var confirmed = false
            var dismissed = false
            setContent {
                AlertDialogContent(
                    title = "Log out?",
                    message = "You can log back in.",
                    confirmLabel = "Log out",
                    onConfirm = { confirmed = true },
                    dismissLabel = "Cancel",
                    onDismiss = { dismissed = true },
                )
            }
            onNodeWithText("Log out").performClick()
            onNodeWithText("Cancel").performClick()
            assertThat(confirmed).isTrue()
            assertThat(dismissed).isTrue()
        }
}
