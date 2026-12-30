package dev.hossain.hilight.feature.settings.aitutor

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo

/**
 * UI events for the AI Coding Tutor (BYOK) settings screen.
 */
sealed interface AiTutorSettingsEvent : CircuitUiEvent {
    data object NavigateBack : AiTutorSettingsEvent

    data object OpenChat : AiTutorSettingsEvent

    data class OpenProviderConfig(
        val provider: ChatProvider,
    ) : AiTutorSettingsEvent

    data class SetProvider(
        val provider: ChatProvider,
    ) : AiTutorSettingsEvent

    data class SetApiKey(
        val apiKey: String,
    ) : AiTutorSettingsEvent

    data class SetCustomModel(
        val model: String,
    ) : AiTutorSettingsEvent

    data class SetCustomEndpoint(
        val endpoint: String,
    ) : AiTutorSettingsEvent

    data class SetAutoTitleAndTagging(
        val enabled: Boolean,
    ) : AiTutorSettingsEvent

    data object FetchModels : AiTutorSettingsEvent

    data class SelectModel(
        val modelId: String,
    ) : AiTutorSettingsEvent

    data object TestConnection : AiTutorSettingsEvent

    data object ClearUnpinnedHistory : AiTutorSettingsEvent

    data object ClearAllHistory : AiTutorSettingsEvent

    data object DismissFeedback : AiTutorSettingsEvent
}

/**
 * UI state for the AI Coding Tutor (BYOK) settings screen.
 */
data class AiTutorSettingsState(
    val chatSettings: ChatSettings = ChatSettings.Default,
    val availableModels: List<AiModelInfo> = emptyList(),
    val isLoadingModels: Boolean = false,
    val isValidatingKey: Boolean = false,
    val accountInfo: ProviderAccountInfo? = null,
    val savedThreadCount: Int = 0,
    val unpinnedThreadCount: Int = 0,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val eventSink: (AiTutorSettingsEvent) -> Unit = {},
) : CircuitUiState
