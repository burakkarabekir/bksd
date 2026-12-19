package com.bksd.navigation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.bksd.components.ListItem
import com.bksd.components.Screen
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.Tokens
import com.bksd.design.tokens.baselineTheme
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TabBarScreenshotTest {
    private fun ComposeUiTest.capture(
        name: String,
        useDark: Boolean,
    ) {
        setContent {
            ProvideTheme(theme = baselineTheme, useDark = useDark) {
                Screen(
                    bottomBar = {
                        TabBar(
                            navigator = remember { PreviewNavigator() },
                            label = { tab -> tab.id },
                            accessory = {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    BasicText(
                                        text = "Accessory",
                                        style = Tokens.typography.labelLarge.copy(color = Tokens.colors.onSurface),
                                    )
                                }
                            },
                            trailingAction = {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    BasicText(
                                        text = "S",
                                        style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onSurface),
                                    )
                                }
                            },
                        ) { tab, tint ->
                            BasicText(text = tab.id.take(1), style = Tokens.typography.titleMedium.copy(color = tint))
                        }
                    },
                ) {
                    Column(modifier = Modifier.fillMaxSize().background(Tokens.colors.background)) {
                        repeat(20) { index ->
                            ListItem(headline = "Row ${index + 1}", supportingText = "Content under the bar")
                        }
                    }
                }
            }
        }
        waitForIdle()
        onRoot().captureRoboImage(this, filePath = "$name.png")
    }

    @Test
    fun tabBarLight() = runComposeUiTest { capture(name = "tab_bar_light", useDark = false) }

    @Test
    fun tabBarDark() = runComposeUiTest { capture(name = "tab_bar_dark", useDark = true) }
}
