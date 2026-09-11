package dev.hossain.hilight.feature.settings

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.screens.OssLicensesScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SettingsPresenterTest {
    @Test
    fun `initial state emits default settings and app version`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val state = awaitItem()
                assertThat(state.settings).isEqualTo(AppearanceSettings.Default)
                assertThat(state.appVersion).isEqualTo("0.1.0")
            }
        }

    @Test
    fun `setting theme mode updates repository and emits new state`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                assertThat(initial.settings.themeMode).isEqualTo(ThemeMode.SYSTEM)

                initial.eventSink(SettingsEvent.SetThemeMode(ThemeMode.DARK))

                val updated = awaitItem()
                assertThat(updated.settings.themeMode).isEqualTo(ThemeMode.DARK)
            }
        }

    @Test
    fun `setting light and dark theme ids updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetLightThemeId("github-light"))
                val lightUpdated = awaitItem()
                assertThat(lightUpdated.settings.lightThemeId).isEqualTo("github-light")

                lightUpdated.eventSink(SettingsEvent.SetDarkThemeId("atom-one-dark"))
                val darkUpdated = awaitItem()
                assertThat(darkUpdated.settings.darkThemeId).isEqualTo("atom-one-dark")
            }
        }

    @Test
    fun `setting font size updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetFontSize(18))
                val updated = awaitItem()
                assertThat(updated.settings.fontSize).isEqualTo(18)
            }
        }

    @Test
    fun `setting monospace family updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetMonospaceFamily("jetbrains-mono"))
                val updated = awaitItem()
                assertThat(updated.settings.monospaceFamily).isEqualTo("jetbrains-mono")
            }
        }

    @Test
    fun `toggling line numbers and soft wrap updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                assertThat(initial.settings.showLineNumbers).isTrue()
                assertThat(initial.settings.softWrap).isTrue()

                initial.eventSink(SettingsEvent.SetShowLineNumbers(false))
                val afterNumbers = awaitItem()
                assertThat(afterNumbers.settings.showLineNumbers).isFalse()

                afterNumbers.eventSink(SettingsEvent.SetSoftWrap(false))
                val afterWrap = awaitItem()
                assertThat(afterWrap.settings.softWrap).isFalse()
            }
        }

    @Test
    fun `open oss licenses navigates to OssLicensesScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.OpenOssLicenses)

                assertThat(navigator.awaitNextScreen()).isEqualTo(OssLicensesScreen)
            }
        }

    @Test
    fun `setting chat provider to OpenRouter updates provider and sets default model`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                assertThat(initial.chatSettings.provider).isEqualTo(dev.hossain.hilight.core.model.ChatProvider.CLOUDFLARE_DEMO)

                initial.eventSink(SettingsEvent.SetChatProvider(dev.hossain.hilight.core.model.ChatProvider.OPENROUTER_BYOK))
                val updated = awaitItem()
                assertThat(updated.chatSettings.provider).isEqualTo(dev.hossain.hilight.core.model.ChatProvider.OPENROUTER_BYOK)
                assertThat(updated.chatSettings.customModel).isEqualTo(dev.hossain.hilight.core.model.ChatSettings.DEFAULT_OPENROUTER_MODEL)
            }
        }

    @Test
    fun `setting chat provider to OpenCode updates provider and sets default model`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetChatProvider(dev.hossain.hilight.core.model.ChatProvider.OPENCODE_BYOK))
                // Provider update will be followed by default model update
                var latest = awaitItem()
                if (latest.chatSettings.customModel != dev.hossain.hilight.core.model.ChatSettings.DEFAULT_OPENCODE_MODEL) {
                    latest = awaitItem()
                }
                assertThat(latest.chatSettings.provider).isEqualTo(dev.hossain.hilight.core.model.ChatProvider.OPENCODE_BYOK)
                assertThat(latest.chatSettings.customModel).isEqualTo(dev.hossain.hilight.core.model.ChatSettings.DEFAULT_OPENCODE_MODEL)
            }
        }

    @Test
    fun `setting chat api key, custom model, and endpoint updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetChatApiKey("test-key-123"))
                val afterApiKey = awaitItem()
                assertThat(afterApiKey.chatSettings.apiKey).isEqualTo("test-key-123")

                afterApiKey.eventSink(SettingsEvent.SetChatCustomModel("my-custom-model"))
                val afterModel = awaitItem()
                assertThat(afterModel.chatSettings.customModel).isEqualTo("my-custom-model")

                afterModel.eventSink(SettingsEvent.SetChatCustomEndpoint("https://example.com/v1"))
                val afterEndpoint = awaitItem()
                assertThat(afterEndpoint.chatSettings.customEndpointUrl).isEqualTo("https://example.com/v1")
            }
        }

    @Test
    fun `fetching models without api key sets error message`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(SettingsEvent.FetchModels)

                val errorState = awaitItem()
                assertThat(errorState.modelsErrorMessage).isEqualTo("Please enter an API key first")
            }
        }

    @Test
    fun `fetching models with valid api key updates available models and account info`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialChatSettings =
                        dev.hossain.hilight.core.model.ChatSettings(
                            provider = dev.hossain.hilight.core.model.ChatProvider.OPENROUTER_BYOK,
                            apiKey = "valid-test-key",
                        ),
                )
            val testModels =
                listOf(
                    dev.hossain.hilight.core.model.AiModelInfo(
                        id = "meta-llama/llama-3.1-8b-instruct:free",
                        name = "Llama 3.1 8B",
                        isFree = true,
                    ),
                    dev.hossain.hilight.core.model.AiModelInfo(
                        id = "anthropic/claude-3.5-sonnet",
                        name = "Claude 3.5 Sonnet",
                        isFree = false,
                    ),
                )
            val testAccountInfo =
                dev.hossain.hilight.core.model.ProviderAccountInfo(
                    isValid = true,
                    label = "Test User Key",
                    creditRemaining = 5.0,
                )
            repository.availableModelsResult = Result.success(testModels)
            repository.validateKeyResult = Result.success(testAccountInfo)

            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(SettingsEvent.FetchModels)

                var state = awaitItem()
                while (state.isLoadingModels || state.availableModels.isEmpty()) {
                    state = awaitItem()
                }

                assertThat(state.availableModels).isEqualTo(testModels)
                assertThat(state.accountInfo).isEqualTo(testAccountInfo)
                assertThat(state.modelsErrorMessage).isNull()
            }
        }

    @Test
    fun `selecting model updates customModel in repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(SettingsEvent.SelectModel("deepseek/deepseek-chat"))

                val updated = awaitItem()
                assertThat(updated.chatSettings.customModel).isEqualTo("deepseek/deepseek-chat")
            }
        }
}
