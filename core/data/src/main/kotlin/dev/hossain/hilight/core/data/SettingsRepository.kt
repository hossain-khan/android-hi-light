package dev.hossain.hilight.core.data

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
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppearanceSettings>
    val chatSettings: Flow<ChatSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setLightThemeId(id: String)

    suspend fun setDarkThemeId(id: String)

    suspend fun setFontSize(size: Int)

    suspend fun setMonospaceFamily(family: String)

    suspend fun setShowLineNumbers(show: Boolean)

    suspend fun setSoftWrap(softWrap: Boolean)

    suspend fun setSnippetListViewMode(mode: SnippetListViewMode)

    suspend fun updateSettings(settings: AppearanceSettings)

    suspend fun setChatProvider(provider: ChatProvider)

    suspend fun setChatApiKey(apiKey: String)

    suspend fun setChatProviderApiKey(
        provider: ChatProvider,
        apiKey: String,
    )

    suspend fun setChatCustomModel(model: String)

    suspend fun setChatCustomEndpoint(endpoint: String)

    suspend fun setChatAutoTitleAndTagging(enabled: Boolean)

    suspend fun updateChatSettings(settings: ChatSettings)

    suspend fun fetchAvailableModels(
        provider: ChatProvider,
        apiKey: String,
        endpointUrl: String = "",
    ): Result<List<AiModelInfo>>

    suspend fun validateKey(
        provider: ChatProvider,
        apiKey: String,
    ): Result<ProviderAccountInfo>
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SettingsRepositoryImpl(
    private val appearanceSettingsRepository: AppearanceSettingsRepository,
    private val chatSettingsRepository: ChatSettingsRepository,
    private val chatStreamingClient: ChatStreamingClient,
) : SettingsRepository {
    override val settings: Flow<AppearanceSettings> = appearanceSettingsRepository.settings
    override val chatSettings: Flow<ChatSettings> = chatSettingsRepository.settings

    override suspend fun setThemeMode(mode: ThemeMode) {
        appearanceSettingsRepository.setThemeMode(mode)
    }

    override suspend fun setLightThemeId(id: String) {
        appearanceSettingsRepository.setLightThemeId(id)
    }

    override suspend fun setDarkThemeId(id: String) {
        appearanceSettingsRepository.setDarkThemeId(id)
    }

    override suspend fun setFontSize(size: Int) {
        appearanceSettingsRepository.setFontSize(size)
    }

    override suspend fun setMonospaceFamily(family: String) {
        appearanceSettingsRepository.setMonospaceFamily(family)
    }

    override suspend fun setShowLineNumbers(show: Boolean) {
        appearanceSettingsRepository.setShowLineNumbers(show)
    }

    override suspend fun setSoftWrap(softWrap: Boolean) {
        appearanceSettingsRepository.setSoftWrap(softWrap)
    }

    override suspend fun setSnippetListViewMode(mode: SnippetListViewMode) {
        appearanceSettingsRepository.setSnippetListViewMode(mode)
    }

    override suspend fun updateSettings(settings: AppearanceSettings) {
        appearanceSettingsRepository.updateSettings(settings)
    }

    override suspend fun setChatProvider(provider: ChatProvider) {
        chatSettingsRepository.setProvider(provider)
    }

    override suspend fun setChatApiKey(apiKey: String) {
        chatSettingsRepository.setApiKey(apiKey)
    }

    override suspend fun setChatProviderApiKey(
        provider: ChatProvider,
        apiKey: String,
    ) {
        chatSettingsRepository.setProviderApiKey(provider, apiKey)
    }

    override suspend fun setChatCustomModel(model: String) {
        chatSettingsRepository.setCustomModel(model)
    }

    override suspend fun setChatCustomEndpoint(endpoint: String) {
        chatSettingsRepository.setCustomEndpointUrl(endpoint)
    }

    override suspend fun setChatAutoTitleAndTagging(enabled: Boolean) {
        chatSettingsRepository.setAutoTitleAndTagging(enabled)
    }

    override suspend fun updateChatSettings(settings: ChatSettings) {
        chatSettingsRepository.updateSettings(settings)
    }

    override suspend fun fetchAvailableModels(
        provider: ChatProvider,
        apiKey: String,
        endpointUrl: String,
    ): Result<List<AiModelInfo>> =
        runCatching {
            when (provider) {
                ChatProvider.OPENROUTER_BYOK -> {
                    chatStreamingClient.fetchOpenRouterModels(apiKey)
                }

                ChatProvider.OPENCODE_BYOK -> {
                    chatStreamingClient.fetchOpenCodeModels(
                        apiKey = apiKey,
                        endpointUrl = endpointUrl.ifBlank { ChatSettings.DEFAULT_OPENCODE_URL },
                    )
                }

                ChatProvider.CLOUDFLARE_DEMO, ChatProvider.CUSTOM -> {
                    emptyList()
                }
            }
        }

    override suspend fun validateKey(
        provider: ChatProvider,
        apiKey: String,
    ): Result<ProviderAccountInfo> =
        runCatching {
            when (provider) {
                ChatProvider.OPENROUTER_BYOK -> {
                    chatStreamingClient.fetchOpenRouterKeyInfo(apiKey)
                }

                ChatProvider.OPENCODE_BYOK -> {
                    // OpenCode verifies via models catalog fetch
                    chatStreamingClient.fetchOpenCodeModels(
                        apiKey = apiKey,
                        endpointUrl = ChatSettings.DEFAULT_OPENCODE_URL,
                    )
                    ProviderAccountInfo(
                        isValid = true,
                        label = "OpenCode Zen Active",
                        creditRemaining = null,
                        isFreeTier = false,
                    )
                }

                ChatProvider.CLOUDFLARE_DEMO -> {
                    ProviderAccountInfo(
                        isValid = true,
                        label = "Cloudflare AI Tutor (Free)",
                    )
                }

                ChatProvider.CUSTOM -> {
                    ProviderAccountInfo(
                        isValid = true,
                        label = "Custom Provider",
                    )
                }
            }
        }
}
