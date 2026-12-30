package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.AppearanceSettingsRepository
import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.network.ChatStreamingClient
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {
    private lateinit var fakeAppearanceRepo: FakeAppearanceSettingsRepo
    private lateinit var fakeChatSettingsRepo: FakeChatSettingsRepo
    private lateinit var fakeStreamingClient: ChatStreamingClient
    private lateinit var settingsRepository: SettingsRepository

    @Before
    fun setup() {
        fakeAppearanceRepo = FakeAppearanceSettingsRepo()
        fakeChatSettingsRepo = FakeChatSettingsRepo()
        fakeStreamingClient =
            object : ChatStreamingClient {
                override fun streamCloudflareChat(
                    request: CloudflareChatRequest,
                    endpointUrl: String,
                ): Flow<String> = emptyFlow()

                override fun streamOpenRouterChat(
                    request: OpenRouterChatRequest,
                    apiKey: String,
                    endpointUrl: String,
                ): Flow<String> = emptyFlow()

                override suspend fun fetchOpenRouterModels(apiKey: String): List<AiModelInfo> = emptyList()

                override suspend fun fetchOpenRouterKeyInfo(apiKey: String): ProviderAccountInfo =
                    ProviderAccountInfo(isValid = true, label = "Test Key")

                override suspend fun fetchOpenCodeModels(
                    apiKey: String,
                    endpointUrl: String,
                ): List<AiModelInfo> = emptyList()
            }
        settingsRepository = SettingsRepositoryImpl(fakeAppearanceRepo, fakeChatSettingsRepo, fakeStreamingClient)
    }

    @Test
    fun delegatesToAppearanceSettingsRepository() =
        runTest {
            settingsRepository.settings.test {
                assertThat(awaitItem()).isEqualTo(AppearanceSettings.Default)

                settingsRepository.setThemeMode(ThemeMode.DARK)
                val updated = awaitItem()
                assertThat(updated.themeMode).isEqualTo(ThemeMode.DARK)

                settingsRepository.setLightThemeId("solarized-light")
                val withTheme = awaitItem()
                assertThat(withTheme.lightThemeId).isEqualTo("solarized-light")

                settingsRepository.setFontSize(18)
                val withFont = awaitItem()
                assertThat(withFont.fontSize).isEqualTo(18)

                settingsRepository.setSnippetListViewMode(SnippetListViewMode.COMPACT)
                val withViewMode = awaitItem()
                assertThat(withViewMode.snippetListViewMode).isEqualTo(SnippetListViewMode.COMPACT)
            }
        }

    @Test
    fun delegatesToChatSettingsRepository() =
        runTest {
            settingsRepository.chatSettings.test {
                assertThat(awaitItem()).isEqualTo(ChatSettings.Default)

                settingsRepository.setChatProvider(ChatProvider.OPENCODE_BYOK)
                val updatedProvider = awaitItem()
                assertThat(updatedProvider.provider).isEqualTo(ChatProvider.OPENCODE_BYOK)

                settingsRepository.setChatApiKey("sk-sample")
                val updatedKey = awaitItem()
                assertThat(updatedKey.apiKey).isEqualTo("sk-sample")

                settingsRepository.setChatCustomModel("my-model")
                val updatedModel = awaitItem()
                assertThat(updatedModel.customModel).isEqualTo("my-model")

                settingsRepository.setChatCustomEndpoint("https://my-endpoint.com")
                val updatedEndpoint = awaitItem()
                assertThat(updatedEndpoint.customEndpointUrl).isEqualTo("https://my-endpoint.com")
            }
        }

    private class FakeAppearanceSettingsRepo : AppearanceSettingsRepository {
        private val state = MutableStateFlow(AppearanceSettings.Default)
        override val settings: Flow<AppearanceSettings> = state

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setLightThemeId(id: String) {
            state.value = state.value.copy(lightThemeId = id)
        }

        override suspend fun setDarkThemeId(id: String) {
            state.value = state.value.copy(darkThemeId = id)
        }

        override suspend fun setFontSize(size: Int) {
            state.value = state.value.copy(fontSize = size)
        }

        override suspend fun setMonospaceFamily(family: String) {
            state.value = state.value.copy(monospaceFamily = family)
        }

        override suspend fun setShowLineNumbers(show: Boolean) {
            state.value = state.value.copy(showLineNumbers = show)
        }

        override suspend fun setSoftWrap(softWrap: Boolean) {
            state.value = state.value.copy(softWrap = softWrap)
        }

        override suspend fun setSnippetListViewMode(mode: SnippetListViewMode) {
            state.value = state.value.copy(snippetListViewMode = mode)
        }

        override suspend fun updateSettings(settings: AppearanceSettings) {
            state.value = settings
        }
    }

    private class FakeChatSettingsRepo : ChatSettingsRepository {
        private val state = MutableStateFlow(ChatSettings.Default)
        override val settings: Flow<ChatSettings> = state

        override suspend fun setProvider(provider: ChatProvider) {
            state.value = state.value.copy(provider = provider)
        }

        override suspend fun setApiKey(apiKey: String) {
            state.value = state.value.copy(apiKey = apiKey)
        }

        override suspend fun setProviderApiKey(
            provider: ChatProvider,
            apiKey: String,
        ) {
            val updatedKeys = state.value.providerApiKeys.toMutableMap()
            if (apiKey.isBlank()) {
                updatedKeys.remove(provider)
            } else {
                updatedKeys[provider] = apiKey
            }
            state.value =
                state.value.copy(
                    providerApiKeys = updatedKeys,
                    apiKey = if (state.value.provider == provider) apiKey else state.value.apiKey,
                )
        }

        override suspend fun setCustomModel(model: String) {
            state.value = state.value.copy(customModel = model)
        }

        override suspend fun setCustomEndpointUrl(url: String) {
            state.value = state.value.copy(customEndpointUrl = url)
        }

        override suspend fun setAutoTitleAndTagging(enabled: Boolean) {
            state.value = state.value.copy(autoTitleAndTagging = enabled)
        }

        override suspend fun updateSettings(settings: ChatSettings) {
            state.value = settings
        }
    }
}
