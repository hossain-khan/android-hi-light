package dev.hossain.hilight.feature.snippetdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SnippetDetailUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSnippet =
        Snippet(
            id = 100L,
            title = "Fibonacci Generator",
            code = "fun fib(n: Int): Int = if (n <= 1) n else fib(n - 1) + fib(n - 2)",
            language = "kotlin",
            isSaved = false,
        )

    @Test
    fun tappingEditFab_dispatchesEditSnippetEvent() {
        val capturedEvents = mutableListOf<SnippetDetailEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetail(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Edit snippet", useUnmergedTree = true).performClick()
        assertThat(capturedEvents).contains(SnippetDetailEvent.EditSnippet)
    }

    @Test
    fun tappingRunButton_dispatchesRunCodeEvent() {
        val capturedEvents = mutableListOf<SnippetDetailEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetail(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                                isPlaygroundSupported = true,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithContentDescription("Run code snippet").performClick()
        assertThat(capturedEvents).contains(SnippetDetailEvent.RunCode())
    }

    @Test
    fun tappingBookmark_dispatchesToggleSavedEvent() {
        val capturedEvents = mutableListOf<SnippetDetailEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetail(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithContentDescription("Save to notebook (keep permanently)").performClick()
        assertThat(capturedEvents).contains(SnippetDetailEvent.ToggleSaved)
    }

    @Test
    fun deleteConfirmationDialog_confirmClick_dispatchesConfirmDeleteEvent() {
        val capturedEvents = mutableListOf<SnippetDetailEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetail(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                                showDeleteConfirmation = true,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Delete snippet?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delete").performClick()
        assertThat(capturedEvents).contains(SnippetDetailEvent.ConfirmDelete)
    }
}
