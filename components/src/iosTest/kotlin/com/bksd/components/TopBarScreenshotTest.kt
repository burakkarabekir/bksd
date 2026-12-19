@file:OptIn(ExperimentalRoborazziApi::class)

package com.bksd.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.baselineTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

class TopBarScreenshotTest {
    private fun ComposeUiTest.capture(
        name: String,
        useDark: Boolean,
    ) {
        setContent {
            ProvideTheme(theme = baselineTheme, useDark = useDark) {
                Screen(
                    topBar = {
                        TopBar(
                            title = "Products",
                            largeTitle = true,
                            actions = { Button(text = "Edit", onClick = {}, style = ButtonStyle.Ghost) },
                        )
                    },
                ) { padding ->
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        repeat(6) { index ->
                            ListItem(headline = "Row ${index + 1}", supportingText = "Supporting text")
                        }
                    }
                }
            }
        }
        waitForIdle()
        onRoot().captureRoboImage(this, filePath = "$name.png")
    }

    @Test
    fun largeTitleLight() = runComposeUiTest { capture(name = "top_bar_large_light", useDark = false) }

    @Test
    fun largeTitleDark() = runComposeUiTest { capture(name = "top_bar_large_dark", useDark = true) }
}
