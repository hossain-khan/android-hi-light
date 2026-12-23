package dev.hossain.hilight.feature.showcase

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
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
class ShowcaseUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createDefaultState(eventSink: (ShowcaseEvent) -> Unit = {}): ShowcaseState =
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
            eventSink = eventSink,
        )

    @Test
    fun clickingSectionTab_dispatchesSelectSectionEvent() {
        val capturedEvents = mutableListOf<ShowcaseEvent>()
        val state = createDefaultState(eventSink = { capturedEvents.add(it) })

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onNodeWithText("Languages").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.SelectSection(ShowcaseSection.LANGUAGES))

        composeTestRule.onNodeWithText("Lines").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.SelectSection(ShowcaseSection.LINES))

        composeTestRule.onNodeWithText("Streaming").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.SelectSection(ShowcaseSection.STREAMING))
    }

    @Test
    fun clickingApiRecipesButton_dispatchesSetApiRecipesSheetVisibleEvent() {
        val capturedEvents = mutableListOf<ShowcaseEvent>()
        val state = createDefaultState(eventSink = { capturedEvents.add(it) })

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onNodeWithContentDescription("API Recipes").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.SetApiRecipesSheetVisible(true))
    }

    @Test
    fun clickingBackButton_dispatchesNavigateUpEvent() {
        val capturedEvents = mutableListOf<ShowcaseEvent>()
        val state = createDefaultState(eventSink = { capturedEvents.add(it) })

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.NavigateUp)
    }

    @Test
    fun clickingCropChipInLinesSection_dispatchesToggleLineRangeCropEvent() {
        val capturedEvents = mutableListOf<ShowcaseEvent>()
        val state =
            createDefaultState(eventSink = { capturedEvents.add(it) }).copy(
                selectedSection = ShowcaseSection.LINES,
                isLineRangeCropped = true,
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ShowcaseContent(state = state)
                }
            }
        }

        composeTestRule.onNodeWithText("Crop 6..17").performClick()
        assertThat(capturedEvents).contains(ShowcaseEvent.ToggleLineRangeCrop)
    }
}
