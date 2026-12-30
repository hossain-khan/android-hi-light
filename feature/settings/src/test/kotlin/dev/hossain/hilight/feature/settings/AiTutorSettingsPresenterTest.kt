package dev.hossain.hilight.feature.settings

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiProviderConfigScreen
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.testing.FakeChatRepository
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.feature.settings.aitutor.AiTutorSettingsEvent
import dev.hossain.hilight.feature.settings.aitutor.AiTutorSettingsPresenter
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AiTutorSettingsPresenterTest {
    @Test
    fun `navigate back pops screen from navigator`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.NavigateBack)

                navigator.awaitPop()
            }
        }

    @Test
    fun `open provider config navigates to AiProviderConfigScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.OpenProviderConfig(ChatProvider.OPENROUTER_BYOK))

                assertThat(navigator.awaitNextScreen()).isEqualTo(AiProviderConfigScreen(ChatProvider.OPENROUTER_BYOK.name))
            }
        }

    @Test
    fun `open chat navigates to ChatScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.OpenChat)

                assertThat(navigator.awaitNextScreen()).isEqualTo(ChatScreen())
            }
        }

    @Test
    fun `setting chat provider to OpenRouter updates provider and sets default model`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                assertThat(initial.chatSettings.provider).isEqualTo(ChatProvider.CLOUDFLARE_DEMO)

                initial.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.OPENROUTER_BYOK))
                val updated = awaitItem()
                assertThat(updated.chatSettings.provider).isEqualTo(ChatProvider.OPENROUTER_BYOK)
                assertThat(updated.chatSettings.customModel).isEqualTo(ChatSettings.DEFAULT_OPENROUTER_MODEL)
            }
        }

    @Test
    fun `setting chat provider to OpenCode updates provider and sets default model`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()

                initial.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.OPENCODE_BYOK))
                var latest = awaitItem()
                if (latest.chatSettings.customModel != ChatSettings.DEFAULT_OPENCODE_MODEL) {
                    latest = awaitItem()
                }
                assertThat(latest.chatSettings.provider).isEqualTo(ChatProvider.OPENCODE_BYOK)
                assertThat(latest.chatSettings.customModel).isEqualTo(ChatSettings.DEFAULT_OPENCODE_MODEL)
            }
        }

    @Test
    fun `setting chat api key, custom model, and endpoint updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()

                initial.eventSink(AiTutorSettingsEvent.SetApiKey("test-key-123"))
                val afterApiKey = awaitItem()
                assertThat(afterApiKey.chatSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK)).isEqualTo("test-key-123")

                afterApiKey.eventSink(AiTutorSettingsEvent.SetCustomModel("my-custom-model"))
                val afterModel = awaitItem()
                assertThat(afterModel.chatSettings.customModel).isEqualTo("my-custom-model")

                afterModel.eventSink(AiTutorSettingsEvent.SetCustomEndpoint("https://example.com/v1"))
                val afterEndpoint = awaitItem()
                assertThat(afterEndpoint.chatSettings.customEndpointUrl).isEqualTo("https://example.com/v1")
            }
        }

    @Test
    fun `fetching models without api key sets error message`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.FetchModels)

                val errorState = awaitItem()
                assertThat(errorState.errorMessage).isEqualTo("Please enter an API key first")
            }
        }

    @Test
    fun `fetching models with valid api key updates available models and account info`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialChatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            apiKey = "valid-test-key",
                        ),
                )
            val testModels =
                listOf(
                    AiModelInfo(
                        id = "meta-llama/llama-3.1-8b-instruct:free",
                        name = "Llama 3.1 8B",
                        isFree = true,
                    ),
                    AiModelInfo(
                        id = "anthropic/claude-3.5-sonnet",
                        name = "Claude 3.5 Sonnet",
                        isFree = false,
                    ),
                )
            val testAccountInfo =
                ProviderAccountInfo(
                    isValid = true,
                    label = "Test User Key",
                    creditRemaining = 5.0,
                )
            repository.availableModelsResult = Result.success(testModels)
            repository.validateKeyResult = Result.success(testAccountInfo)

            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.FetchModels)

                var state = awaitItem()
                while (state.isLoadingModels || state.availableModels.isEmpty()) {
                    state = awaitItem()
                }

                assertThat(state.availableModels).isEqualTo(testModels)
                assertThat(state.accountInfo).isEqualTo(testAccountInfo)
                assertThat(state.errorMessage).isNull()
            }
        }

    @Test
    fun `selecting model updates customModel in repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.SelectModel("deepseek/deepseek-chat"))

                val updated = awaitItem()
                assertThat(updated.chatSettings.customModel).isEqualTo("deepseek/deepseek-chat")
            }
        }

    @Test
    fun `test connection with Cloudflare demo succeeds immediately`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, FakeChatRepository()) }) {
                val initial = awaitItem()
                initial.eventSink(AiTutorSettingsEvent.TestConnection)

                var state = awaitItem()
                while (state.isValidatingKey) {
                    state = awaitItem()
                }

                assertThat(state.successMessage).contains("ready to use")
            }
        }

    @Test
    fun `clear unpinned and clear all history update thread counts`() =
        runTest {
            val repository = FakeSettingsRepository()
            val chatRepository =
                FakeChatRepository().apply {
                    seedThread(ChatThread(id = "pinned", title = "Pinned", isPinned = true))
                    seedThread(ChatThread(id = "unpinned", title = "Unpinned", isPinned = false))
                }
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, chatRepository) }) {
                var state = awaitItem()
                while (state.savedThreadCount != 2) {
                    state = awaitItem()
                }
                assertThat(state.unpinnedThreadCount).isEqualTo(1)

                state.eventSink(AiTutorSettingsEvent.ClearUnpinnedHistory)
                while (state.savedThreadCount != 1) {
                    state = awaitItem()
                }
                assertThat(state.unpinnedThreadCount).isEqualTo(0)

                state.eventSink(AiTutorSettingsEvent.ClearAllHistory)
                while (state.savedThreadCount != 0) {
                    state = awaitItem()
                }
                assertThat(state.successMessage).isEqualTo("All chat history cleared.")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `set auto title and tagging updates chat settings`() =
        runTest {
            val repository = FakeSettingsRepository()
            val chatRepository = FakeChatRepository()
            val navigator = FakeNavigator(root = AiTutorSettingsScreen)

            presenterTestOf({ AiTutorSettingsPresenter(navigator, repository, chatRepository) }) {
                val initial = awaitItem()
                assertThat(initial.chatSettings.autoTitleAndTagging).isTrue()

                initial.eventSink(AiTutorSettingsEvent.SetAutoTitleAndTagging(false))
                val updated = awaitItem()
                assertThat(updated.chatSettings.autoTitleAndTagging).isFalse()
                cancelAndIgnoreRemainingEvents()
            }
        }
}
