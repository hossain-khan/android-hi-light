package dev.hossain.hilight.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlaygroundDisclaimerDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `displays disclaimer text and buttons`() {
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundDisclaimerDialog(
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Enable Code Execution?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Accept & Enable").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun `confirm button triggers onConfirm callback`() {
        var confirmed = false
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundDisclaimerDialog(
                    onConfirm = { confirmed = true },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Accept & Enable").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun `dismiss button triggers onDismiss callback`() {
        var dismissed = false
        composeTestRule.setContent {
            HiLightTheme {
                PlaygroundDisclaimerDialog(
                    onConfirm = {},
                    onDismiss = { dismissed = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }
}
