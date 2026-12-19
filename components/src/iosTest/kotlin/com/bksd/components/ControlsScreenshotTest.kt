package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.Tokens
import com.bksd.design.tokens.baselineTheme
import io.github.takahirom.roborazzi.captureRoboImage
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ControlsScreenshotTest {
    private fun ComposeUiTest.capture(
        name: String,
        useDark: Boolean,
    ) {
        setContent {
            ProvideTheme(theme = baselineTheme, useDark = useDark) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Tokens.colors.background,
                            ).padding(Tokens.spacing.space4),
                    verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
                ) {
                    Button(text = "Primary", onClick = {})
                    Button(text = "Secondary", onClick = {}, style = ButtonStyle.Secondary)
                    Button(text = "Ghost", onClick = {}, style = ButtonStyle.Ghost)
                    Button(text = "Disabled", onClick = {}, enabled = false)
                    SegmentedControl(
                        options = persistentListOf("One", "Two", "Three"),
                        selectedIndex = 1,
                        onSelect = {},
                    )
                    TextField(state = TextFieldState(), label = "Email", placeholder = "you@example.com")
                    TextField(state = TextFieldState("abc"), label = "Password", errorText = "Too short")
                    ListItem(headline = "List item", supportingText = "Supporting text")
                    Card {
                        BasicText(
                            text = "Card",
                            style = Tokens.typography.bodyLarge.copy(color = Tokens.colors.onSurface),
                        )
                    }
                }
            }
        }
        waitForIdle()
        onRoot().captureRoboImage(this, filePath = "$name.png")
    }

    @Test
    fun controlsLight() = runComposeUiTest { capture(name = "controls_light", useDark = false) }

    @Test
    fun controlsDark() = runComposeUiTest { capture(name = "controls_dark", useDark = true) }

    @Test
    fun glassOverContent() =
        runComposeUiTest {
            setContent {
                ProvideTheme(theme = baselineTheme, useDark = false) {
                    val backdrop = rememberGlassBackdropState()
                    Box(modifier = Modifier.fillMaxSize().background(Tokens.colors.background)) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .glassBackdrop(
                                        backdrop,
                                    ).background(Tokens.colors.background),
                        ) {
                            repeat(20) { index ->
                                ListItem(headline = "Row ${index + 1}", supportingText = "Content under the glass")
                            }
                        }
                        GlassSurface(
                            modifier =
                                Modifier
                                    .align(
                                        Alignment.BottomCenter,
                                    ).padding(16.dp)
                                    .fillMaxWidth()
                                    .height(64.dp),
                            backdrop = backdrop,
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                BasicText(
                                    text = "Glass",
                                    style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onSurface),
                                )
                            }
                        }
                    }
                }
            }
            waitForIdle()
            onRoot().captureRoboImage(this, filePath = "glass_over_content.png")
        }

    @Test
    fun ownGlassOverContent() =
        runComposeUiTest {
            setContent {
                ProvideTheme(theme = baselineTheme, useDark = false) {
                    val backdrop = rememberGlassBackdropState()
                    val theme = Tokens.glass
                    val own =
                        GlassTokens(
                            tint = Color(0x9933AADD),
                            blurRadius = 4.dp,
                            edgeHighlight = theme.edgeHighlight,
                            edgeShade = theme.edgeShade,
                        )
                    Box(modifier = Modifier.fillMaxSize().background(Tokens.colors.background)) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .glassBackdrop(
                                        backdrop,
                                    ).background(Tokens.colors.background),
                        ) {
                            repeat(20) { index ->
                                ListItem(headline = "Row ${index + 1}", supportingText = "Content under the glass")
                            }
                        }
                        GlassSurface(
                            modifier =
                                Modifier
                                    .align(
                                        Alignment.BottomCenter,
                                    ).padding(16.dp)
                                    .fillMaxWidth()
                                    .height(64.dp),
                            backdrop = backdrop,
                            glass = own,
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                BasicText(
                                    text = "Own glass",
                                    style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onSurface),
                                )
                            }
                        }
                    }
                }
            }
            waitForIdle()
            onRoot().captureRoboImage(this, filePath = "own_glass_over_content.png")
        }
}
