package dev.hossain.hilight.core.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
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
class ExportScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun exportCard_midnight_kotlin() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            fun calculateFibonacci(n: Int): Long {
                                if (n <= 1) return n.toLong()
                                return calculateFibonacci(n - 1) + calculateFibonacci(n - 2)
                            }
                            """.trimIndent(),
                        language = "kotlin",
                        title = "Fibonacci.kt",
                        config =
                            ExportConfig(
                                background = ExportBackground.MIDNIGHT,
                                themeId = "atom-one-dark",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = true,
                                showWindowControls = true,
                                showTitle = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_midnight_kotlin.png")
    }

    @Test
    fun exportCard_breeze_typescript() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            export function debounce<T extends (...args: any[]) => void>(
                              func: T,
                              delay: number
                            ): (...args: Parameters<T>) => void {
                              let timeoutId: ReturnType<typeof setTimeout>;
                              return (...args: Parameters<T>) => {
                                clearTimeout(timeoutId);
                                timeoutId = setTimeout(() => func(...args), delay);
                              };
                            }
                            """.trimIndent(),
                        language = "typescript",
                        title = "debounce.ts",
                        config =
                            ExportConfig(
                                background = ExportBackground.BREEZE,
                                themeId = "dracula-dark",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = true,
                                showWindowControls = true,
                                showTitle = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_breeze_typescript.png")
    }

    @Test
    fun exportCard_sunset_rust() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            pub fn divide(dividend: f64, divisor: f64) -> Result<f64, String> {
                                if divisor == 0.0 {
                                    Err(String::from("Cannot divide by zero"))
                                } else {
                                    Ok(dividend / divisor)
                                }
                            }
                            """.trimIndent(),
                        language = "rust",
                        title = "math.rs",
                        config =
                            ExportConfig(
                                background = ExportBackground.SUNSET,
                                themeId = "tomorrow-night",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = true,
                                showWindowControls = true,
                                showTitle = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_sunset_rust.png")
    }

    @Test
    fun exportCard_containerless_minimal() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            const greeting = "Hello, frameless export!";
                            console.log(greeting);
                            """.trimIndent(),
                        language = "javascript",
                        title = null,
                        config =
                            ExportConfig(
                                background = ExportBackground.OBSIDIAN,
                                themeId = "atom-one-dark",
                                paddingDp = 24,
                                showLineNumbers = false,
                                showTitleBar = false,
                                showLanguage = false,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_containerless_minimal.png")
    }

    @Test
    fun exportCard_containerless_emerald_python() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            def calculate_stats(numbers: list[int]) -> dict:
                                return {"min": min(numbers), "max": max(numbers), "sum": sum(numbers)}
                            """.trimIndent(),
                        language = "python",
                        title = null,
                        config =
                            ExportConfig(
                                background = ExportBackground.EMERALD,
                                themeId = "dracula-dark",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = false,
                                showLanguage = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_containerless_emerald_python.png")
    }

    @Test
    fun exportCard_transparent_kotlin() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            val isTransparent = true
                            println("No gradient background!")
                            """.trimIndent(),
                        language = "kotlin",
                        title = "Transparent.kt",
                        config =
                            ExportConfig(
                                background = ExportBackground.TRANSPARENT,
                                themeId = "atom-one-dark",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = true,
                                showWindowControls = true,
                                showTitle = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_transparent_kotlin.png")
    }

    @Test
    fun exportCard_breeze_light_tomorrow_python() {
        composeTestRule.setContent {
            // Ambient theme is dark, but the exported snippet uses a light theme (Tomorrow)
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ExportableSnippetCard(
                        code =
                            """
                            class Status(Enum):
                                ACTIVE = "active"
                                PAUSED = "paused"
                            """.trimIndent(),
                        language = "python",
                        title = "status.py",
                        config =
                            ExportConfig(
                                background = ExportBackground.BREEZE,
                                themeId = "tomorrow",
                                paddingDp = 24,
                                showLineNumbers = true,
                                showTitleBar = true,
                                showWindowControls = true,
                                showTitle = true,
                                showLanguage = true,
                            ),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/export_card_breeze_light_tomorrow_python.png")
    }
}
