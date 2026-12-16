package dev.hossain.hilight.feature.chat

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ChatContentBackHandlerTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun pressingBack_whileStreaming_triggersStopStreamingOnly() {
        val receivedEvents = mutableListOf<ChatEvent>()
        val state =
            ChatState(
                activeThreadId = "thread-1",
                activeThreadTitle = "Write code",
                messages =
                    listOf(
                        ChatUiMessage(
                            id = "1",
                            isUser = true,
                            rawText = "Write code",
                            segments = listOf(ChatSegment.Prose("Write code")),
                        ),
                    ),
                currentInput = "",
                selectedLanguage = null,
                isStreaming = true,
                errorMessage = null,
                snackbarMessage = null,
                appearanceSettings = AppearanceSettings.Default,
                eventSink = { event -> receivedEvents.add(event) },
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.activity.onBackPressedDispatcher.onBackPressed()

        assertTrue(
            "Expected StopStreaming event when back is pressed while streaming",
            receivedEvents.contains(ChatEvent.StopStreaming),
        )
        assertEquals(
            "Expected only StopStreaming (non-destructive back handling)",
            1,
            receivedEvents.size,
        )
    }

    @Test
    fun pressingBack_whenIdleWithMessages_doesNotDestroyConversation() {
        val receivedEvents = mutableListOf<ChatEvent>()
        val state =
            ChatState(
                activeThreadId = "thread-1",
                activeThreadTitle = "Hello AI",
                messages =
                    listOf(
                        ChatUiMessage(
                            id = "1",
                            isUser = true,
                            rawText = "Hello AI",
                            segments = listOf(ChatSegment.Prose("Hello AI")),
                        ),
                        ChatUiMessage(
                            id = "2",
                            isUser = false,
                            rawText = "Hello User",
                            segments = listOf(ChatSegment.Prose("Hello User")),
                        ),
                    ),
                currentInput = "",
                selectedLanguage = null,
                isStreaming = false,
                errorMessage = null,
                snackbarMessage = null,
                appearanceSettings = AppearanceSettings.Default,
                eventSink = { event -> receivedEvents.add(event) },
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    ChatContent(state = state)
                }
            }
        }

        composeTestRule.activity.onBackPressedDispatcher.onBackPressed()

        assertEquals(
            "Expected no destructive events when pressing back while idle",
            0,
            receivedEvents.size,
        )
    }
}
