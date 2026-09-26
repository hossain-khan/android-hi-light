package dev.hossain.hilight.feature.snippetlist

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.Tag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SnippetListScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSnippets =
        listOf(
            Snippet(
                id = 1L,
                title = "Binary Search in Kotlin",
                code =
                    """
                    fun binarySearch(arr: IntArray, target: Int): Int {
                        var low = 0
                        var high = arr.size - 1
                        return -1
                    }
                    """.trimIndent(),
                language = "kotlin",
                tags = listOf(Tag(name = "algorithms")),
                isSaved = true,
                createdAt = 1700000000000L,
                updatedAt = 1700000000000L,
                lastViewedAt = 1700000000000L,
            ),
            Snippet(
                id = 2L,
                title = "Quick Sort Algorithm",
                code =
                    """
                    def quicksort(arr):
                        if len(arr) <= 1:
                            return arr
                        pivot = arr[len(arr) // 2]
                        return arr
                    """.trimIndent(),
                language = "python",
                tags = listOf(Tag(name = "algorithms")),
                isSaved = false,
                createdAt = 1699900000000L,
                updatedAt = 1699900000000L,
                lastViewedAt = 1699900000000L,
            ),
        )

    @Test
    fun snippetList_empty_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state = SnippetListState(),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_empty_light.png")
    }

    @Test
    fun snippetList_empty_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    SnippetList(
                        state = SnippetListState(),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_empty_dark.png")
    }

    @Test
    fun snippetList_populated_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = sampleSnippets,
                                availableLanguages = listOf("kotlin", "python"),
                                availableTags = listOf("algorithms", "android", "compose"),
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_populated_light.png")
    }

    @Test
    fun snippetList_populated_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = sampleSnippets,
                                availableLanguages = listOf("kotlin", "python"),
                                availableTags = listOf("algorithms", "android", "compose"),
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_populated_dark.png")
    }

    @Test
    fun snippetList_searchFilterExpanded_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                searchQuery = "quick",
                                snippets = sampleSnippets,
                                availableLanguages = listOf("kotlin", "python"),
                                availableTags = listOf("algorithms", "android", "compose"),
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_search_filter_expanded_light.png")
    }

    @Test
    fun snippetList_compact_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = sampleSnippets,
                                availableLanguages = listOf("kotlin", "python"),
                                availableTags = listOf("algorithms"),
                                viewMode = SnippetListViewMode.COMPACT,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_compact_light.png")
    }

    @Test
    fun snippetList_compact_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    SnippetList(
                        state =
                            SnippetListState(
                                snippets = sampleSnippets,
                                availableLanguages = listOf("kotlin", "python"),
                                availableTags = listOf("algorithms"),
                                viewMode = SnippetListViewMode.COMPACT,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_list_compact_dark.png")
    }
}
