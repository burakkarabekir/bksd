package com.bksd.design.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ThemeProvisionUiTest {
    @Test
    fun `dark flag selects the dark set`() =
        runComposeUiTest {
            var background: Color? = null
            setContent {
                ProvideTheme(baselineTheme, useDark = true) {
                    background = Tokens.colors.background
                }
            }
            assertThat(background).isEqualTo(baselineTheme.dark.colors.background)
        }

    @Test
    fun `light flag selects the light set`() =
        runComposeUiTest {
            var background: Color? = null
            setContent {
                ProvideTheme(baselineTheme, useDark = false) {
                    background = Tokens.colors.background
                }
            }
            assertThat(background).isEqualTo(baselineTheme.light.colors.background)
        }

    @Test
    fun `reads reflect a custom provided theme`() =
        runComposeUiTest {
            val swapped = Theme(light = baselineTheme.dark, dark = baselineTheme.light)
            var accent: Color? = null
            var space: Dp? = null
            var fast: Int? = null
            setContent {
                ProvideTheme(swapped, useDark = false) {
                    accent = Tokens.colors.accent
                    space = Tokens.spacing.space4
                    fast = Tokens.motion.fastMillis
                }
            }
            assertThat(accent).isEqualTo(baselineTheme.dark.colors.accent)
            assertThat(space).isEqualTo(baselineTheme.dark.spacing.space4)
            assertThat(fast).isEqualTo(baselineTheme.dark.motion.fastMillis)
        }

    @Test
    fun `reads without a provider fall back to the baseline light set`() =
        runComposeUiTest {
            var background: Color? = null
            var title: Long? = null
            setContent {
                background = Tokens.colors.background
                title =
                    Tokens.typography.titleLarge.fontSize.value
                        .toLong()
            }
            assertThat(background).isEqualTo(baselineTheme.light.colors.background)
            assertThat(title).isEqualTo(
                baselineTheme.light.typography.titleLarge.fontSize.value
                    .toLong(),
            )
        }

    @Test
    fun `reduced motion removes overshoot and keeps stiffness`() =
        runComposeUiTest {
            var spatial: MotionSpring? = null
            var reduced: Boolean? = null
            setContent {
                ProvideTheme(baselineTheme, useDark = false, reduceMotion = true) {
                    spatial = Tokens.motion.defaultSpatial
                    reduced = Tokens.reduceMotion
                }
            }
            assertThat(spatial?.dampingRatio).isEqualTo(1f)
            assertThat(spatial?.stiffness).isEqualTo(baselineTheme.light.motion.defaultSpatial.stiffness)
            assertThat(reduced).isEqualTo(true)
        }

    @Test
    fun `motion is untouched without the reduced motion flag`() =
        runComposeUiTest {
            var spatial: MotionSpring? = null
            var reduced: Boolean? = null
            setContent {
                ProvideTheme(baselineTheme, useDark = false) {
                    spatial = Tokens.motion.defaultSpatial
                    reduced = Tokens.reduceMotion
                }
            }
            assertThat(spatial).isEqualTo(baselineTheme.light.motion.defaultSpatial)
            assertThat(reduced).isEqualTo(false)
        }
}
