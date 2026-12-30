package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository(
    initialSettings: AppearanceSettings = AppearanceSettings.Default,
    initialChatSettings: ChatSettings = ChatSettings.Default,
) : SettingsRepository {
    private val _settings = MutableStateFlow(initialSettings)
    override val settings: Flow<AppearanceSettings> = _settings.asStateFlow()

    private val _chatSettings = MutableStateFlow(initialChatSettings)
    override val chatSettings: Flow<ChatSettings> = _chatSettings.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    override suspend fun setLightThemeId(id: String) {
        _settings.value = _settings.value.copy(lightThemeId = id)
    }

    override suspend fun setDarkThemeId(id: String) {
        _settings.value = _settings.value.copy(darkThemeId = id)
    }

    override suspend fun setFontSize(size: Int) {
        _settings.value = _settings.value.copy(fontSize = size)
    }

    override suspend fun setMonospaceFamily(family: String) {
        _settings.value = _settings.value.copy(monospaceFamily = family)
    }

    override suspend fun setShowLineNumbers(show: Boolean) {
        _settings.value = _settings.value.copy(showLineNumbers = show)
    }

    override suspend fun setSoftWrap(softWrap: Boolean) {
        _settings.value = _settings.value.copy(softWrap = softWrap)
    }

    override suspend fun setSnippetListViewMode(mode: SnippetListViewMode) {
        _settings.value = _settings.value.copy(snippetListViewMode = mode)
    }

    override suspend fun updateSettings(settings: AppearanceSettings) {
        _settings.value = settings
    }

    override suspend fun setChatProvider(provider: ChatProvider) {
        val current = _chatSettings.value
        _chatSettings.value =
            current.copy(
                provider = provider,
                apiKey = current.apiKeyFor(provider),
            )
    }

    override suspend fun setChatApiKey(apiKey: String) {
        val current = _chatSettings.value
        val target =
            if (current.provider == ChatProvider.CLOUDFLARE_DEMO) {
                ChatProvider.OPENROUTER_BYOK
            } else {
                current.provider
            }
        setChatProviderApiKey(target, apiKey)
    }

    override suspend fun setChatProviderApiKey(
        provider: ChatProvider,
        apiKey: String,
    ) {
        val current = _chatSettings.value
        val updatedKeys = current.providerApiKeys.toMutableMap()
        if (apiKey.isBlank()) {
            updatedKeys.remove(provider)
        } else {
            updatedKeys[provider] = apiKey
        }
        _chatSettings.value =
            current.copy(
                providerApiKeys = updatedKeys,
                apiKey = if (current.provider == provider) apiKey else current.apiKey,
            )
    }

    override suspend fun setChatCustomModel(model: String) {
        _chatSettings.value = _chatSettings.value.copy(customModel = model)
    }

    override suspend fun setChatCustomEndpoint(endpoint: String) {
        _chatSettings.value = _chatSettings.value.copy(customEndpointUrl = endpoint)
    }

    override suspend fun setChatAutoTitleAndTagging(enabled: Boolean) {
        _chatSettings.value = _chatSettings.value.copy(autoTitleAndTagging = enabled)
    }

    override suspend fun updateChatSettings(settings: ChatSettings) {
        _chatSettings.value = settings
    }

    var availableModelsResult: Result<List<AiModelInfo>> =
        Result.success(emptyList())

    var validateKeyResult: Result<ProviderAccountInfo> =
        Result.success(
            ProviderAccountInfo(
                isValid = true,
                label = "Test Provider",
            ),
        )

    override suspend fun fetchAvailableModels(
        provider: ChatProvider,
        apiKey: String,
        endpointUrl: String,
    ): Result<List<AiModelInfo>> = availableModelsResult

    override suspend fun validateKey(
        provider: ChatProvider,
        apiKey: String,
    ): Result<ProviderAccountInfo> = validateKeyResult
}
