package dev.hossain.hilight.feature.chat

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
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
class ChatScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chat_empty_light() {
        val state =
            ChatState(
                messages = emptyList(),
                currentInput = "",
                selectedLanguage = "kotlin",
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun chat_empty_dark() {
        val state =
            ChatState(
                messages = emptyList(),
                currentInput = "",
                selectedLanguage = "kotlin",
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun chat_conversation_dark() {
        val state =
            ChatState(
                messages =
                    listOf(
                        ChatUiMessage(
                            id = "1",
                            isUser = true,
                            rawText = "How do I create a coroutine flow in Kotlin?",
                            segments = listOf(ChatSegment.Prose("How do I create a coroutine flow in Kotlin?")),
                        ),
                        ChatUiMessage(
                            id = "2",
                            isUser = false,
                            rawText = "You can use the `flow` builder from kotlinx.coroutines:",
                            segments =
                                listOf(
                                    ChatSegment.Prose("You can use the `flow` builder from kotlinx.coroutines:"),
                                    ChatSegment.Code(
                                        language = "kotlin",
                                        code =
                                            "fun countUp(): Flow<Int> = flow {\n" +
                                                "    for (i in 1..5) {\n" +
                                                "        delay(1000L)\n" +
                                                "        emit(i)\n" +
                                                "    }\n}",
                                        isComplete = true,
                                    ),
                                    ChatSegment.Prose("Collect it in a coroutine scope using `.collect { ... }`."),
                                ),
                        ),
                    ),
                currentInput = "",
                selectedLanguage = "kotlin",
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun chat_streaming_dark() {
        val state =
            ChatState(
                messages =
                    listOf(
                        ChatUiMessage(
                            id = "1",
                            isUser = true,
                            rawText = "Write a binary search in Rust",
                            segments = listOf(ChatSegment.Prose("Write a binary search in Rust")),
                        ),
                        ChatUiMessage(
                            id = "2",
                            isUser = false,
                            rawText = "Thinking...",
                            segments = emptyList(),
                            isStreaming = true,
                        ),
                    ),
                currentInput = "",
                selectedLanguage = "rust",
                isStreaming = true,
                errorMessage = null,
                snackbarMessage = null,
                eventSink = {},
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }
}
