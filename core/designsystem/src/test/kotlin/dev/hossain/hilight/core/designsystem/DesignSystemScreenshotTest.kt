package dev.hossain.hilight.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.component.ExpressiveEmptyState
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.component.SnippetCard
import dev.hossain.hilight.core.designsystem.component.TagChipRow
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class DesignSystemScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyState_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    ExpressiveEmptyState(
                        icon = Icons.Default.Info,
                        title = "No Snippets Found",
                        description = "Your saved code snippets will appear here.",
                        actionLabel = "Create Snippet",
                        onAction = {},
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/empty_state_light.png")
    }

    @Test
    fun emptyState_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    ExpressiveEmptyState(
                        icon = Icons.Default.Info,
                        title = "No Snippets Found",
                        description = "Your saved code snippets will appear here.",
                        actionLabel = "Create Snippet",
                        onAction = {},
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/empty_state_dark.png")
    }

    @Test
    fun chips_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LanguageChip(language = "kotlin")
                        TagChipRow(tags = listOf("room", "compose", "metro", "circuit"))
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/chips_light.png")
    }

    @Test
    fun chips_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LanguageChip(language = "kotlin")
                        TagChipRow(tags = listOf("room", "compose", "metro", "circuit"))
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/chips_dark.png")
    }

    @Test
    fun snippetCard_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    SnippetCard(
                        title = "Room Database Builder",
                        language = "kotlin",
                        updatedAtFormatted = "10m ago",
                        tags = listOf("android", "sqlite", "room"),
                        isSaved = true,
                        onSaveClick = {},
                        onClick = {},
                        modifier = Modifier.padding(16.dp),
                        codePreview = {
                            Surface(
                                color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = androidx.compose.material3.MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "val db = Room.databaseBuilder(ctx, AppDb::class.java, \"app.db\").build()",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_card_light.png")
    }

    @Test
    fun snippetCard_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    SnippetCard(
                        title = "Room Database Builder",
                        language = "kotlin",
                        updatedAtFormatted = "10m ago",
                        tags = listOf("android", "sqlite", "room"),
                        isSaved = true,
                        onSaveClick = {},
                        onClick = {},
                        modifier = Modifier.padding(16.dp),
                        codePreview = {
                            Surface(
                                color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = androidx.compose.material3.MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "val db = Room.databaseBuilder(ctx, AppDb::class.java, \"app.db\").build()",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_card_dark.png")
    }

    @Test
    fun snippetCard_overflowTags_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    SnippetCard(
                        title = "ch := make(chan int)",
                        language = "go",
                        updatedAtFormatted = "1m ago",
                        tags = listOf("ai-chat", "go", "code", "everyday", "allday", "concurrency"),
                        isSaved = true,
                        onSaveClick = {},
                        onClick = {},
                        modifier = Modifier.padding(16.dp),
                        codePreview = {
                            Surface(
                                color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLowest,
                                shape = androidx.compose.material3.MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "ch := make(chan int)\nch <- 1 // DEADLOCK!",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        },
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/snippet_card_overflow_tags_dark.png")
    }

    @Test
    fun languagePicker_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Select Language",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "kotlin",
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/language_picker_light.png")
    }

    @Test
    fun languagePicker_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Select Language",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "kotlin",
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/language_picker_dark.png")
    }

    @Test
    fun playgroundOutput_success_cached_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                Surface {
                    dev.hossain.hilight.core.designsystem.component.PlaygroundOutputContent(
                        language = "kotlin",
                        result =
                            dev.hossain.hilight.core.model.PlaygroundExecutionResult.Success(
                                output = "Result: 42\nProgram executed in 18ms",
                                isCached = true,
                                executionTimeMs = 18,
                                version = "Kotlin 2.4.0",
                            ),
                        isLoading = false,
                        onRerun = {},
                        onDismiss = {},
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/playground_output_success_cached_light.png")
    }

    @Test
    fun playgroundOutput_compilation_error_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    dev.hossain.hilight.core.designsystem.component.PlaygroundOutputContent(
                        language = "rust",
                        result =
                            dev.hossain.hilight.core.model.PlaygroundExecutionResult.CompilationError(
                                diagnostic = "error[E0425]: cannot find value `x` in this scope\n --> src/main.rs:2:5",
                                isCached = false,
                                executionTimeMs = 85,
                            ),
                        isLoading = false,
                        onRerun = {},
                        onDismiss = {},
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/playground_output_compilation_error_dark.png")
    }
}
