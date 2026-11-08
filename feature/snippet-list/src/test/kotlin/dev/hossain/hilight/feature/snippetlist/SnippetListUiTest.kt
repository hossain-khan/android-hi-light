package dev.hossain.hilight.feature.snippetlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
class SnippetListUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyState_isDisplayed_whenSnippetsListIsEmpty() {
        val capturedEvents = mutableListOf<SnippetListEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = emptyList(),
                                hasSnippets = false,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Your Code Notebook is Empty").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create new snippet").performClick()
        assertThat(capturedEvents).contains(SnippetListEvent.CreateSnippetClicked)
    }

    @Test
    fun snippetCard_click_dispatchesSnippetClickedEvent() {
        val capturedEvents = mutableListOf<SnippetListEvent>()
        val sampleSnippet =
            Snippet(
                id = 42L,
                title = "Binary Search",
                code = "fun binarySearch() = true",
                language = "kotlin",
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = listOf(sampleSnippet),
                                hasSnippets = true,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Binary Search").assertIsDisplayed()
        composeTestRule.onNodeWithText("Binary Search").performClick()

        assertThat(capturedEvents).contains(SnippetListEvent.SnippetClicked(42L))
    }

    @Test
    fun fab_click_dispatchesCreateSnippetClickedEvent() {
        val capturedEvents = mutableListOf<SnippetListEvent>()
        val sampleSnippet =
            Snippet(
                id = 1L,
                title = "Test Snippet",
                code = "val a = 1",
                language = "kotlin",
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = listOf(sampleSnippet),
                                hasSnippets = true,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("New snippet", useUnmergedTree = true).performClick()
        assertThat(capturedEvents).contains(SnippetListEvent.CreateSnippetClicked)
    }
}
