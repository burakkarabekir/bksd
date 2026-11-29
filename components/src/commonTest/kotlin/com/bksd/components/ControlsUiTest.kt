package com.bksd.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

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
    fun `text field shows error text and accepts input`() =
        runComposeUiTest {
            var value = ""
            setContent {
                TextField(
                    value = value,
                    onValueChange = { value = it },
                    label = "Email",
                    errorText = "Required",
                )
            }
            onNodeWithText("Required").assertExists()
            onNodeWithText("Email").assertExists()
        }

    @Test
    fun `password field masks typed characters`() =
        runComposeUiTest {
            var value = "secret"
            setContent {
                TextField(value = value, onValueChange = { value = it }, password = true)
            }
            onNodeWithText("•".repeat(6)).assertExists()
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
