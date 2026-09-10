package dev.hossain.hilight.core.highlight

import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.ui.CodeBlock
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
class CodeBlockScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleCode =
        """
        fun calculateTotal(items: List<Item>): Double {
            return items.sumOf { it.price }
        }
        """.trimIndent()

    private val prebuiltSample: AnnotatedString =
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("fun ")
            }
            withStyle(SpanStyle(color = Color(0xFF61AFEF))) {
                append("calculateTotal")
            }
            append("(items: List<Item>): Double {\n    ")
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("return ")
            }
            append("items.sumOf { it.price }\n}")
        }

    @Test
    fun codeBlock_highlighted_seam() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    CodeBlock(
                        code = sampleCode,
                        language = "kotlin",
                        prebuiltHighlight = prebuiltSample,
                        appearanceSettings = AppearanceSettings(showLineNumbers = true),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/code_block_highlighted.png")
    }

    @Test
    fun codeBlock_degraded_mode() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    CodeBlock(
                        code = sampleCode,
                        language = "kotlin",
                        isDegradedOverride = true,
                        appearanceSettings = AppearanceSettings(showLineNumbers = true),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/code_block_degraded.png")
    }

    @Test
    fun codeBlock_loading_state() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                Surface {
                    CodeBlock(
                        code = sampleCode,
                        language = "kotlin",
                        isLoadingOverride = true,
                        appearanceSettings = AppearanceSettings(showLineNumbers = true),
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/code_block_loading.png")
    }
}
