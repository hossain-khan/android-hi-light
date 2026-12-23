package dev.hossain.hilight.feature.showcase

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.feature.showcase.model.ComposableRecipeId
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ShowcaseScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showcase_themes_dark() {
        val state =
            ShowcaseState(
                selectedSection = ShowcaseSection.THEMES,
                availableThemes = HiLightThemeRegistry.themes,
                selectedThemeId = "tomorrow-night",
                activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("tomorrow-night", isDark = true),
                availableSamples = ShowcaseSamples.allSamples,
                selectedSample = ShowcaseSamples.pythonSample,
                appearanceSettings = AppearanceSettings.Default,
                streamingCode = "",
                isStreamingActive = false,
                parseDurationMs = 15L,
                isEngineWarmed = true,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun showcase_languages_light() {
        val state =
            ShowcaseState(
                selectedSection = ShowcaseSection.LANGUAGES,
                availableThemes = HiLightThemeRegistry.themes,
                selectedThemeId = "github-light",
                activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("github-light", isDark = false),
                availableSamples = ShowcaseSamples.allSamples,
                selectedSample = ShowcaseSamples.pythonSample,
                appearanceSettings = AppearanceSettings.Default,
                streamingCode = "",
                isStreamingActive = false,
                parseDurationMs = 12L,
                isEngineWarmed = true,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun showcase_streaming_dark() {
        val state =
            ShowcaseState(
                selectedSection = ShowcaseSection.STREAMING,
                availableThemes = HiLightThemeRegistry.themes,
                selectedThemeId = "dracula-dark",
                activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("dracula-dark", isDark = true),
                availableSamples = ShowcaseSamples.allSamples,
                selectedSample = ShowcaseSamples.pythonSample,
                appearanceSettings = AppearanceSettings.Default,
                streamingCode = ShowcaseSamples.streamingSample.take(180),
                isStreamingActive = true,
                streamingSpeedMultiplier = 2.0f,
                parseDurationMs = 8L,
                isEngineWarmed = true,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun showcase_lines_dark() {
        val state =
            ShowcaseState(
                selectedSection = ShowcaseSection.LINES,
                availableThemes = HiLightThemeRegistry.themes,
                selectedThemeId = "tomorrow-night",
                activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("tomorrow-night", isDark = true),
                availableSamples = ShowcaseSamples.allSamples,
                selectedSample = ShowcaseSamples.kotlinSample,
                appearanceSettings = AppearanceSettings.Default,
                streamingCode = "",
                isStreamingActive = false,
                isLineRangeCropped = true,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun showcase_api_recipes_sheet_dark() {
        val state =
            ShowcaseState(
                availableThemes = HiLightThemeRegistry.themes,
                selectedThemeId = "tomorrow-night",
                activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("tomorrow-night", isDark = true),
                availableSamples = ShowcaseSamples.allSamples,
                selectedSample = ShowcaseSamples.pythonSample,
                appearanceSettings = AppearanceSettings.Default,
                streamingCode = ShowcaseSamples.streamingSample.take(180),
                isStreamingActive = false,
                isApiRecipesSheetVisible = true,
                selectedRecipeId = ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        ShowcaseApiRecipesSheetContent(
                            state = state,
                            onDismiss = {},
                            onSelectRecipe = {},
                        )
                    }
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }
}
