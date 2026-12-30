package dev.hossain.hilight.feature.settings.aitutor

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo

/**
 * UI events for the full-screen AI provider configuration screen.
 */
sealed interface AiProviderConfigEvent : CircuitUiEvent {
    data object NavigateBack : AiProviderConfigEvent

    data object OpenChat : AiProviderConfigEvent

    data object ActivateProvider : AiProviderConfigEvent

    data class SetApiKey(
        val apiKey: String,
    ) : AiProviderConfigEvent

    data class SetCustomModel(
        val model: String,
    ) : AiProviderConfigEvent

    data class SetCustomEndpoint(
        val endpoint: String,
    ) : AiProviderConfigEvent

    data object FetchModels : AiProviderConfigEvent

    data class SelectModel(
        val modelId: String,
    ) : AiProviderConfigEvent

    data object TestConnection : AiProviderConfigEvent

    data object DismissFeedback : AiProviderConfigEvent
}

/**
 * UI state for the full-screen AI provider configuration screen.
 */
data class AiProviderConfigState(
    val provider: ChatProvider = ChatProvider.CLOUDFLARE_DEMO,
    val chatSettings: ChatSettings = ChatSettings.Default,
    val availableModels: List<AiModelInfo> = emptyList(),
    val isLoadingModels: Boolean = false,
    val isValidatingKey: Boolean = false,
    val accountInfo: ProviderAccountInfo? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val eventSink: (AiProviderConfigEvent) -> Unit = {},
) : CircuitUiState {
    val isActiveProvider: Boolean
        get() = chatSettings.provider == provider
}

internal fun ChatProvider.displayName(): String =
    when (this) {
        ChatProvider.CLOUDFLARE_DEMO -> "Cloudflare Workers AI"
        ChatProvider.OPENROUTER_BYOK -> "OpenRouter"
        ChatProvider.OPENCODE_BYOK -> "OpenCode"
        ChatProvider.CUSTOM -> "Custom OpenAI Endpoint"
    }

internal fun ChatProvider.isConfigured(chatSettings: ChatSettings): Boolean =
    when (this) {
        ChatProvider.CLOUDFLARE_DEMO -> true
        ChatProvider.OPENROUTER_BYOK, ChatProvider.OPENCODE_BYOK -> chatSettings.apiKeyFor(this).isNotBlank()
        ChatProvider.CUSTOM -> chatSettings.customEndpointUrl.isNotBlank()
    }

internal fun resolveChatProvider(name: String): ChatProvider =
    ChatProvider.entries.firstOrNull { it.name == name } ?: ChatProvider.CLOUDFLARE_DEMO
