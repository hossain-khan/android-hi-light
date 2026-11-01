package dev.hossain.hilight.core.highlight.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.google.common.truth.Truth.assertThat
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.engine.HljsSelectors
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ThemePalettePreviewTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun themePalettePreview_rendersExpectedColorDotsCount() {
        val theme = HighlightTheme.tomorrowNight()
        composeTestRule.setContent {
            HiLightTheme {
                ThemePalettePreview(theme = theme)
            }
        }
        // Tomorrow Night theme provides text, keyword, string, and comment colors
        composeTestRule.onAllNodesWithTag(THEME_COLOR_DOT_TEST_TAG).assertCountEquals(4)
    }

    @Test
    fun themePalettePreview_rendersForAllBundledThemesWithoutCrashing() {
        composeTestRule.setContent {
            HiLightTheme {
                HiLightThemeRegistry.themes.forEach { descriptor ->
                    ThemePalettePreview(theme = descriptor.theme)
                }
            }
        }
        val expectedTotalDots =
            HiLightThemeRegistry.themes.sumOf { descriptor ->
                val theme = descriptor.theme
                1 +
                    listOfNotNull(
                        theme.colorMap[HljsSelectors.KEYWORD],
                        theme.colorMap[HljsSelectors.STRING],
                        theme.colorMap[HljsSelectors.COMMENT],
                    ).count { it.color != Color.Unspecified }
            }
        composeTestRule.onAllNodesWithTag(THEME_COLOR_DOT_TEST_TAG).assertCountEquals(expectedTotalDots)
    }

    @Test
    fun isDarkSurface_returnsTrueForLuminanceBelowHalf() {
        assertThat(Color.Black.isDarkSurface()).isTrue()
        assertThat(Color(0xFF1D1F21).isDarkSurface()).isTrue()
        assertThat(Color.White.isDarkSurface()).isFalse()
        assertThat(Color(0xFFFFFFFF).isDarkSurface()).isFalse()
    }

    @Test
    fun resolveThemePillContrast_darkBackground_returnsDarkScrimAndLightBorder() {
        val (bg, border) =
            resolveThemePillContrast(
                containerBg = Color(0xFF1D1F21),
                scrimColor = Color.Black,
                lightBorderColor = Color.White,
            )
        assertThat(bg.alpha).isGreaterThan(0.2f)
        assertThat(border.alpha).isGreaterThan(0.1f)
    }

    @Test
    fun resolveThemePillContrast_lightBackground_returnsLightScrimAndDarkBorder() {
        val (bg, border) =
            resolveThemePillContrast(
                containerBg = Color(0xFFFFFFFF),
                scrimColor = Color.Black,
                lightBorderColor = Color.White,
            )
        assertThat(bg.alpha).isLessThan(0.15f)
        assertThat(border.alpha).isLessThan(0.2f)
    }

    @Test
    fun resolveThemeTextColor_specifiedDefaultText_returnsThemeTextColor() {
        val theme = HighlightTheme.tomorrowNight()
        val resolved = resolveThemeTextColor(theme, Color.Black)
        assertThat(resolved).isEqualTo(theme.defaultTextColor)
    }

    @Test
    fun resolveThemeTextColor_unspecifiedDefaultText_fallsBackBasedOnLuminance() {
        val theme = HighlightTheme.fromColorMap("empty", emptyMap())
        val darkFallback =
            resolveThemeTextColor(
                theme = theme,
                containerBg = Color.Black,
                fallbackDark = Color.Red,
                fallbackLight = Color.Blue,
            )
        assertThat(darkFallback).isEqualTo(Color.Red.copy(alpha = 0.9f))

        val lightFallback =
            resolveThemeTextColor(
                theme = theme,
                containerBg = Color.White,
                fallbackDark = Color.Red,
                fallbackLight = Color.Blue,
            )
        assertThat(lightFallback).isEqualTo(Color.Blue.copy(alpha = 0.85f))
    }

    @Test
    fun contrastColors_resolveAppropriatelyForDarkAndLightColorScheme() {
        val darkScheme = darkColorScheme()
        assertThat(darkScheme.contrastLightColor().luminance()).isGreaterThan(0.5f)
        assertThat(darkScheme.contrastDarkColor().luminance()).isLessThan(0.5f)

        val lightScheme = lightColorScheme()
        assertThat(lightScheme.contrastLightColor().luminance()).isGreaterThan(0.5f)
        assertThat(lightScheme.contrastDarkColor().luminance()).isLessThan(0.5f)
    }

    @Test
    fun themePalettePreview_screenshot_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePalettePreview(theme = HighlightTheme.tomorrowNight())
                        ThemePalettePreview(theme = HighlightTheme.draculaDark())
                        ThemePalettePreview(theme = HighlightTheme.atomOneDark())
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/theme_palette_preview_dark.png")
    }

    @Test
    fun themePalettePreview_screenshot_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePalettePreview(theme = HighlightTheme.tomorrow())
                        ThemePalettePreview(theme = HighlightTheme.githubLight())
                        ThemePalettePreview(theme = HighlightTheme.atomOneLight())
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/theme_palette_preview_light.png")
    }
}
