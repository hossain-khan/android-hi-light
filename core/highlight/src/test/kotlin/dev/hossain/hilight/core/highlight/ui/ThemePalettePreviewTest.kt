package dev.hossain.hilight.core.highlight.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ThemePalettePreviewTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun themePalettePreview_rendersForAllBundledThemesWithoutCrashing() {
        composeTestRule.setContent {
            HiLightTheme {
                HiLightThemeRegistry.themes.forEach { descriptor ->
                    ThemePalettePreview(theme = descriptor.theme)
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun themePalettePreview_rendersWithCustomContainerColor() {
        val theme = HighlightTheme.tomorrowNight()
        composeTestRule.setContent {
            HiLightTheme {
                ThemePalettePreview(
                    theme = theme,
                    containerColor = theme.backgroundColor,
                )
            }
        }
        composeTestRule.waitForIdle()
    }
}
