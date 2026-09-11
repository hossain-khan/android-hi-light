package dev.hossain.hilight.core.export

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ExportCardWidthTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun shortCode_usesMinimumWidth() {
        val shortCode = "val x = 42"
        val config = ExportConfig(paddingDp = 24, showLineNumbers = true)

        composeTestRule.setContent {
            val width = rememberExportCardWidth(code = shortCode, config = config, minWidth = 360.dp)
            assertEquals(360.dp, width)
        }
    }

    @Test
    fun longCode_expandsBeyondMinimumWidth() {
        val longCode =
            """
            export function debounce<T extends (...args: any[]) => void>(func: T, delay: number): (...args: Parameters<T>) => void {
                let timeoutId: ReturnType<typeof setTimeout>;
            }
            """.trimIndent()
        val config = ExportConfig(paddingDp = 24, showLineNumbers = true)

        composeTestRule.setContent {
            val width = rememberExportCardWidth(code = longCode, config = config, minWidth = 360.dp)
            assertTrue("Expected width ($width) to be greater than minWidth 360.dp", width > 360.dp)
        }
    }

    @Test
    fun extremelyLongCode_isCappedAtMaximumWidth() {
        val extremeCode = "val veryLongStatement = " + "a".repeat(400) + ";"
        val config = ExportConfig(paddingDp = 24, showLineNumbers = true)

        composeTestRule.setContent {
            val width = rememberExportCardWidth(code = extremeCode, config = config, maxWidth = 1200.dp)
            assertEquals(1200.dp, width)
        }
    }

    @Test
    fun cardWidthAccountsForPaddingDifferences() {
        val code = "val myFunctionWithModerateLengthName = calculateResult(parameterOne, parameterTwo)"
        val compactConfig = ExportConfig(paddingDp = 16, showLineNumbers = true)
        val spaciousConfig = ExportConfig(paddingDp = 32, showLineNumbers = true)

        composeTestRule.setContent {
            val compactWidth = rememberExportCardWidth(code = code, config = compactConfig, minWidth = 300.dp)
            val spaciousWidth = rememberExportCardWidth(code = code, config = spaciousConfig, minWidth = 300.dp)
            assertTrue(
                "Spacious padding ($spaciousWidth) should yield a wider card than compact ($compactWidth)",
                spaciousWidth > compactWidth,
            )
        }
    }
}
