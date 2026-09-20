package dev.hossain.hilight.feature.chat

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSegment
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ChatContentDisclaimerTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun disclaimerNotice_isDisplayed_whenConversationIsEmpty() {
        val state =
            ChatState(
                messages = emptyList(),
                currentInput = "",
                selectedLanguage = null,
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                appearanceSettings = AppearanceSettings.Default,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule
            .onNodeWithText("AI can make mistakes. Verify important code and information.")
            .assertIsDisplayed()
    }

    @Test
    fun disclaimerNotice_isNotDisplayed_whenConversationHasMessages() {
        val state =
            ChatState(
                messages =
                    listOf(
                        ChatUiMessage(
                            id = "1",
                            isUser = true,
                            rawText = "Hello AI",
                            segments = listOf(ChatSegment.Prose("Hello AI")),
                        ),
                    ),
                currentInput = "",
                selectedLanguage = null,
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                appearanceSettings = AppearanceSettings.Default,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule
            .onNodeWithText("AI can make mistakes. Verify important code and information.")
            .assertDoesNotExist()
    }
}
