package dev.hossain.hilight.feature.snippetdetail

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetSource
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
class SnippetDetailScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSnippet =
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
            tags = listOf(Tag(name = "algorithms"), Tag(name = "search")),
            isSaved = true,
            source = SnippetSource.SHARED,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            lastViewedAt = 1700000000000L,
        )

    @Test
    fun snippetDetail_populated_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetailContent(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_detail_populated_light.png")
    }

    @Test
    fun snippetDetail_populated_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    SnippetDetailContent(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_detail_populated_dark.png")
    }

    @Test
    fun snippetDetail_delete_confirmation_dialog() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SnippetDetailContent(
                        state =
                            SnippetDetailState(
                                snippet = sampleSnippet,
                                showDeleteConfirmation = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_detail_delete_dialog.png")
    }
}
