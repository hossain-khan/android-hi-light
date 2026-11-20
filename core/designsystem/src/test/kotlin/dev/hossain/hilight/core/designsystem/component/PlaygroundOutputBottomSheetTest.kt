package dev.hossain.hilight.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlaygroundOutputBottomSheetTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when loading defaults to generic running code message`() {
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundOutputContent(
                    language = "kotlin",
                    result = null,
                    isLoading = true,
                    onRerun = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Running code...").assertIsDisplayed()
        composeTestRule.onNodeWithText("Running on Cloudflare Edge...").assertDoesNotExist()
    }

    @Test
    fun `when custom loading message provided displays custom text`() {
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundOutputContent(
                    language = "python",
                    result = null,
                    isLoading = true,
                    onRerun = {},
                    onDismiss = {},
                    loadingMessage = "Executing script...",
                )
            }
        }

        composeTestRule.onNodeWithText("Executing script...").assertIsDisplayed()
    }

    @Test
    fun `when result and attribution notice provided displays attribution notice and playground button`() {
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundOutputContent(
                    language = "rust",
                    result =
                        PlaygroundExecutionResult.Success(
                            output = "Hello, Rust!",
                            executionTimeMs = 120,
                            version = "1.82.0",
                        ),
                    isLoading = false,
                    attributionNotice = "Rust code execution powered by the Rust Playground (play.rust-lang.org).",
                    upstreamUrl = "https://play.rust-lang.org/",
                    onRerun = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Rust code execution powered by the Rust Playground (play.rust-lang.org).")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Playground").assertIsDisplayed()
    }
}
