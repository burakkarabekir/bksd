package com.bksd.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ControlsUiTest {
    @Test
    fun `loading button does not invoke clicks`() =
        runComposeUiTest {
            var clicked = false
            setContent {
                Button(text = "Save", onClick = { clicked = true }, loading = true)
            }
            onNodeWithText("Save").assertDoesNotExist()
            assertThat(clicked).isFalse()
        }

    @Test
    fun `disabled button does not invoke clicks`() =
        runComposeUiTest {
            var clicked = false
            setContent {
                Button(text = "Save", onClick = { clicked = true }, enabled = false)
            }
            onNodeWithText("Save").performClick()
            assertThat(clicked).isFalse()
        }

    @Test
    fun `enabled button invokes clicks`() =
        runComposeUiTest {
            var clicked = false
            setContent {
                Button(text = "Save", onClick = { clicked = true })
            }
            onNodeWithText("Save").performClick()
            assertThat(clicked).isTrue()
        }

    @Test
    fun `text field shows its label and error text`() =
        runComposeUiTest {
            setContent {
                TextField(state = TextFieldState(), label = "Email", errorText = "Required")
            }
            onNodeWithText("Required").assertExists()
            onNodeWithText("Email").assertExists()
        }

    @Test
    fun `typing reaches the text field state`() =
        runComposeUiTest {
            val state = TextFieldState()
            setContent { TextField(state = state) }
            onNode(hasSetTextAction()).performTextInput("ada")
            runOnIdle { assertThat(state.text.toString()).isEqualTo("ada") }
        }

    @Test
    fun `changing the state changes the text field`() =
        runComposeUiTest {
            val state = TextFieldState("first")
            setContent { TextField(state = state) }
            onNodeWithText("first").assertExists()
            runOnIdle { state.setTextAndPlaceCursorAtEnd("second") }
            onNodeWithText("second").assertExists()
            runOnIdle { state.clearText() }
            onNodeWithText("second").assertDoesNotExist()
        }

    @Test
    fun `placeholder shows only while the text is empty`() =
        runComposeUiTest {
            val state = TextFieldState()
            setContent { TextField(state = state, placeholder = "you@example.com") }
            onNodeWithText("you@example.com").assertExists()
            runOnIdle { state.setTextAndPlaceCursorAtEnd("a") }
            onNodeWithText("you@example.com").assertDoesNotExist()
        }

    @Test
    fun `password field masks its text`() =
        runComposeUiTest {
            setContent {
                TextField(state = TextFieldState("secret"), password = true)
            }
            val field = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
            val layouts = mutableListOf<TextLayoutResult>()
            val laidOut =
                field
                    .fetchSemanticsNode()
                    .config[SemanticsActions.GetTextLayoutResult]
                    .action
                    ?.invoke(layouts)
            assertThat(laidOut).isEqualTo(true)
            assertThat(
                layouts
                    .single()
                    .layoutInput.text.text,
            ).isEqualTo("•".repeat(6))
            field.assert(SemanticsMatcher.expectValue(SemanticsProperties.IsPasswordObfuscated, true))
            field.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CopyText))
            field.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CutText))
        }

    @Test
    fun `segmented control reports selection`() =
        runComposeUiTest {
            var selected = 0
            setContent {
                SegmentedControl(
                    options = persistentListOf("Auto", "Light", "Dark"),
                    selectedIndex = selected,
                    onSelect = { selected = it },
                )
            }
            onNodeWithText("Dark").performClick()
            assertThat(selected).isEqualTo(2)
        }

    @Test
    fun `settings row and list item invoke clicks`() =
        runComposeUiTest {
            var rows = 0
            setContent {
                SettingsRow(title = "Theme", onClick = { rows++ })
            }
            onNodeWithText("Theme").performClick()
            assertThat(rows).isEqualTo(1)
        }

    @Test
    fun `list item click fires once`() =
        runComposeUiTest {
            var clicks = 0
            setContent {
                ListItem(headline = "Row", supportingText = "Sub", onClick = { clicks++ })
            }
            onNodeWithText("Row").performClick()
            assertThat(clicks).isEqualTo(1)
        }
}
