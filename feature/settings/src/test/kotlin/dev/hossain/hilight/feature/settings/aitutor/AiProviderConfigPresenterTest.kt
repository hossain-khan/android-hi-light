package dev.hossain.hilight.feature.settings.aitutor

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiProviderConfigScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AiProviderConfigPresenterTest {
    @Test
    fun `navigate back pops screen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val screen = AiProviderConfigScreen(ChatProvider.OPENROUTER_BYOK.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(AiProviderConfigEvent.NavigateBack)
                navigator.awaitPop()
            }
        }

    @Test
    fun `open chat navigates to ChatScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val screen = AiProviderConfigScreen(ChatProvider.CLOUDFLARE_DEMO.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(AiProviderConfigEvent.OpenChat)
                assertThat(navigator.awaitNextScreen()).isEqualTo(ChatScreen())
            }
        }

    @Test
    fun `activate provider updates active provider and default model`() =
        runTest {
            val repository = FakeSettingsRepository()
            val screen = AiProviderConfigScreen(ChatProvider.OPENROUTER_BYOK.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                val initial = awaitItem()
                assertThat(initial.isActiveProvider).isFalse()

                initial.eventSink(AiProviderConfigEvent.ActivateProvider)
                var latest = awaitItem()
                while (!latest.isActiveProvider || latest.successMessage == null) {
                    latest = awaitItem()
                }

                assertThat(latest.chatSettings.provider).isEqualTo(ChatProvider.OPENROUTER_BYOK)
                assertThat(latest.chatSettings.customModel).isEqualTo(ChatSettings.DEFAULT_OPENROUTER_MODEL)
                assertThat(latest.successMessage).contains("OpenRouter")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `fetching models without api key shows error`() =
        runTest {
            val repository = FakeSettingsRepository()
            val screen = AiProviderConfigScreen(ChatProvider.OPENROUTER_BYOK.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(AiProviderConfigEvent.FetchModels)
                val errorState = awaitItem()
                assertThat(errorState.errorMessage).isEqualTo("Please enter an API key first")
            }
        }

    @Test
    fun `fetching models with valid api key populates models and account info`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialChatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            apiKey = "valid-key",
                        ),
                )
            val testModels =
                listOf(
                    AiModelInfo(id = "anthropic/claude-sonnet-4-5", name = "Claude Sonnet 4.5", isFree = false),
                )
            val testAccount = ProviderAccountInfo(isValid = true, label = "Personal", creditRemaining = 10.0)
            repository.availableModelsResult = Result.success(testModels)
            repository.validateKeyResult = Result.success(testAccount)

            val screen = AiProviderConfigScreen(ChatProvider.OPENROUTER_BYOK.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(AiProviderConfigEvent.FetchModels)
                var latest = awaitItem()
                while (latest.isLoadingModels || latest.availableModels.isEmpty()) {
                    latest = awaitItem()
                }
                assertThat(latest.availableModels).isEqualTo(testModels)
                assertThat(latest.accountInfo).isEqualTo(testAccount)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `setting api key only updates that provider key`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialChatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            providerApiKeys = mapOf(ChatProvider.OPENROUTER_BYOK to "sk-or-key"),
                            apiKey = "sk-or-key",
                        ),
                )
            val screen = AiProviderConfigScreen(ChatProvider.OPENCODE_BYOK.name)
            val navigator = FakeNavigator(root = screen)

            presenterTestOf({ AiProviderConfigPresenter(screen, navigator, repository) }) {
                var initial = awaitItem()
                while (initial.chatSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK) != "sk-or-key") {
                    initial = awaitItem()
                }
                assertThat(initial.chatSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK)).isEqualTo("sk-or-key")
                assertThat(initial.chatSettings.apiKeyFor(ChatProvider.OPENCODE_BYOK)).isEmpty()

                initial.eventSink(AiProviderConfigEvent.SetApiKey("opencode-key"))
                val updated = awaitItem()
                assertThat(updated.chatSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK)).isEqualTo("sk-or-key")
                assertThat(updated.chatSettings.apiKeyFor(ChatProvider.OPENCODE_BYOK)).isEqualTo("opencode-key")
                cancelAndIgnoreRemainingEvents()
            }
        }
}
