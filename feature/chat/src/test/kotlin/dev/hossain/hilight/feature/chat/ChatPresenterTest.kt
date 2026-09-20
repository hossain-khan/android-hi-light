package dev.hossain.hilight.feature.chat

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.data.ChatRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.snippetFingerprint
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ChatPresenterTest {
    private val settingsRepo = FakeSettingsRepository()

    private class FakeChatRepository : ChatRepository {
        val settingsFlow = MutableStateFlow(ChatSettings.Default)
        override val chatSettings: Flow<ChatSettings> = settingsFlow

        var simulatedTokens: List<String> = listOf("Hello", " from", " AI")
        var shouldFail: Boolean = false
        var failureMessage: String = "Inference failed"
        var lastPrompt: String? = null
        var lastLanguage: String? = null

        override suspend fun updateChatSettings(settings: ChatSettings) {
            settingsFlow.value = settings
        }

        override fun sendPrompt(
            prompt: String,
            language: String?,
            conversationHistory: List<ChatMessage>,
            sessionId: String?,
        ): Flow<String> {
            lastPrompt = prompt
            lastLanguage = language
            if (shouldFail) {
                return flow { throw RuntimeException(failureMessage) }
            }
            return flow {
                val acc = StringBuilder()
                for (token in simulatedTokens) {
                    acc.append(token)
                    emit(acc.toString())
                }
            }
        }
    }

    @Test
    fun initial_state_defaults() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val state = awaitItem()
                assertThat(state.messages).isEmpty()
                assertThat(state.currentInput).isEmpty()
                assertThat(state.selectedLanguage).isNull()
                assertThat(state.isStreaming).isFalse()
                assertThat(state.errorMessage).isNull()
            }
        }

    @Test
    fun updateInput_updatesCurrentInput() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("What is a Flow?"))

                val updated = awaitItem()
                assertThat(updated.currentInput).isEqualTo("What is a Flow?")
            }
        }

    @Test
    fun selectLanguage_updatesLanguage() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SelectLanguage("rust"))

                val updated = awaitItem()
                assertThat(updated.selectedLanguage).isEqualTo("rust")
            }
        }

    @Test
    fun sendMessage_streamsResponseAndSegments() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo =
                FakeChatRepository().apply {
                    simulatedTokens =
                        listOf(
                            "Code:\n```kotlin\n",
                            "val x = 1\n",
                            "```\nDone!",
                        )
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Give me code"))

                val typingState = awaitItem()
                typingState.eventSink(ChatEvent.SendMessage)

                // Collect items until messages has size 2 and streaming has finished
                var state = awaitItem()
                while (state.messages.size < 2 || state.isStreaming || state.messages.any { it.isStreaming }) {
                    state = awaitItem()
                }

                assertThat(state.isStreaming).isFalse()
                assertThat(state.messages).hasSize(2)
                val userMsg = state.messages[0]
                val assistantMsg = state.messages[1]

                assertThat(userMsg.isUser).isTrue()
                assertThat(userMsg.rawText).isEqualTo("Give me code")

                assertThat(assistantMsg.isUser).isFalse()
                assertThat(assistantMsg.isStreaming).isFalse()
                assertThat(assistantMsg.segments).isNotEmpty()
                val codeSegment = assistantMsg.segments.filterIsInstance<ChatSegment.Code>().firstOrNull()
                assertThat(codeSegment).isNotNull()
                assertThat(codeSegment?.language).isEqualTo("kotlin")
                assertThat(codeSegment?.isComplete).isTrue()
            }
        }

    @Test
    fun clearConversation_resetsMessages() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Question"))
                val updated = awaitItem()
                updated.eventSink(ChatEvent.SendMessage)

                var state = awaitItem()
                while (state.messages.size < 2 || state.isStreaming || state.messages.any { it.isStreaming }) {
                    state = awaitItem()
                }

                assertThat(state.messages).isNotEmpty()

                state.eventSink(ChatEvent.ClearConversation)
                val cleared = awaitItem()
                assertThat(cleared.messages).isEmpty()
            }
        }

    @Test
    fun saveToNotebook_savesSnippetToRepository() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var updated = awaitItem()
                while (updated.snackbarMessage == null) {
                    updated = awaitItem()
                }
                assertThat(updated.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(updated.savedSnippetFingerprints).contains(snippetFingerprint("val x = 42"))
            }
        }

    @Test
    fun saveToNotebook_togglesSaveAndRemovalOnRepeatedTap() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var updated = awaitItem()
                while (updated.snackbarMessage == null) {
                    updated = awaitItem()
                }
                assertThat(updated.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(updated.savedSnippetFingerprints).contains(snippetFingerprint("val x = 42"))

                // Tap again to unsave / remove
                updated.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var removed = awaitItem()
                while (removed.snackbarMessage != "Removed from Notebook") {
                    removed = awaitItem()
                }
                assertThat(removed.snackbarMessage).isEqualTo("Removed from Notebook")
                assertThat(removed.savedSnippetFingerprints).doesNotContain(snippetFingerprint("val x = 42"))
            }
        }

    @Test
    fun openInEditor_navigatesToSnippetEditorScreen() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.OpenInEditor("fun hello() {}"))

                val goToScreen = navigator.awaitNextScreen()
                assertThat(goToScreen).isEqualTo(SnippetEditorScreen(seedCode = "fun hello() {}"))
            }
        }

    @Test
    fun errorHandling_surfacesErrorMessage() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo =
                FakeChatRepository().apply {
                    shouldFail = true
                    failureMessage = "Daily learning limit reached. Please try again tomorrow."
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Fail prompt"))
                val typing = awaitItem()
                typing.eventSink(ChatEvent.SendMessage)

                var state = awaitItem()
                while (state.errorMessage == null || state.isStreaming) {
                    state = awaitItem()
                }

                assertThat(state.isStreaming).isFalse()
                assertThat(state.errorMessage).contains("Daily learning limit reached")
            }
        }

    @Test
    fun appearance_settings_are_observed_and_passed_to_state() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val state = awaitItem()
                assertThat(state.appearanceSettings).isEqualTo(AppearanceSettings.Default)

                val custom = AppearanceSettings.Default.copy(fontSize = 18, showLineNumbers = false)
                settingsRepo.updateSettings(custom)

                val updatedState = awaitItem()
                assertThat(updatedState.appearanceSettings.fontSize).isEqualTo(18)
                assertThat(updatedState.appearanceSettings.showLineNumbers).isFalse()
            }
        }

    @Test
    fun openAiTutorSettings_navigatesToAiTutorSettingsScreen() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen)
            val chatRepo = FakeChatRepository()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({ ChatPresenter(navigator, chatRepo, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.OpenAiTutorSettings)

                assertThat(navigator.awaitNextScreen()).isEqualTo(AiTutorSettingsScreen)
            }
        }
}
