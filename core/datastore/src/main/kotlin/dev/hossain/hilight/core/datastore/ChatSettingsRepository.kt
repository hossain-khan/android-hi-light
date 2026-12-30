package dev.hossain.hilight.core.datastore

import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import kotlinx.coroutines.flow.Flow

interface ChatSettingsRepository {
    val settings: Flow<ChatSettings>

    suspend fun setProvider(provider: ChatProvider)

    suspend fun setApiKey(apiKey: String)

    suspend fun setProviderApiKey(
        provider: ChatProvider,
        apiKey: String,
    )

    suspend fun setCustomModel(model: String)

    suspend fun setCustomEndpointUrl(url: String)

    suspend fun setAutoTitleAndTagging(enabled: Boolean)

    suspend fun updateSettings(settings: ChatSettings)
}
