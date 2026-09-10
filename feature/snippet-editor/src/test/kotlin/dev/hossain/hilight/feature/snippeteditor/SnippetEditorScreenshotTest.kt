package dev.hossain.hilight.feature.snippeteditor

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SnippetEditorScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun snippetEditor_empty_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetEditorContent(
                        state =
                            SnippetEditorState(
                                title = "",
                                code = "",
                                language = "kotlin",
                                tags = emptyList(),
                                isDirty = false,
                                eventSink = {},
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_editor_empty_light.png")
    }

    @Test
    fun snippetEditor_populated_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetEditorContent(
                        state =
                            SnippetEditorState(
                                id = 1L,
                                title = "QuickSort Algorithm",
                                code =
                                    """
                                    fun quickSort(items: List<Int>): List<Int> {
                                        if (items.size <= 1) return items
                                        val pivot = items[items.size / 2]
                                        val equal = items.filter { it == pivot }
                                        val less = items.filter { it < pivot }
                                        val greater = items.filter { it > pivot }
                                        return quickSort(less) + equal + quickSort(greater)
                                    }
                                    """.trimIndent(),
                                language = "kotlin",
                                tags = listOf("sorting", "recursion"),
                                isDirty = true,
                                eventSink = {},
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_editor_populated_light.png")
    }

    @Test
    fun snippetEditor_populated_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    SnippetEditorContent(
                        state =
                            SnippetEditorState(
                                id = 1L,
                                title = "QuickSort Algorithm",
                                code =
                                    """
                                    fun quickSort(items: List<Int>): List<Int> {
                                        if (items.size <= 1) return items
                                        val pivot = items[items.size / 2]
                                        val equal = items.filter { it == pivot }
                                        val less = items.filter { it < pivot }
                                        val greater = items.filter { it > pivot }
                                        return quickSort(less) + equal + quickSort(greater)
                                    }
                                    """.trimIndent(),
                                language = "kotlin",
                                tags = listOf("sorting", "recursion"),
                                isDirty = true,
                                eventSink = {},
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_editor_populated_dark.png")
    }

    @Test
    fun snippetEditor_discard_dialog() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetEditorContent(
                        state =
                            SnippetEditorState(
                                title = "In-progress edit",
                                code = "val pending = true",
                                language = "kotlin",
                                showDiscardDialog = true,
                                eventSink = {},
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_editor_discard_dialog.png")
    }
}
