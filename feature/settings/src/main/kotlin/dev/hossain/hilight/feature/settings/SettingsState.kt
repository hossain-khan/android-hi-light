package dev.hossain.hilight.feature.settings

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.ThemeMode

sealed interface SettingsEvent : CircuitUiEvent {
    data class SetThemeMode(
        val mode: ThemeMode,
    ) : SettingsEvent

    data class SetLightThemeId(
        val themeId: String,
    ) : SettingsEvent

    data class SetDarkThemeId(
        val themeId: String,
    ) : SettingsEvent

    data class SetFontSize(
        val fontSize: Int,
    ) : SettingsEvent

    data class SetMonospaceFamily(
        val family: String,
    ) : SettingsEvent

    data class SetShowLineNumbers(
        val show: Boolean,
    ) : SettingsEvent

    data class SetSoftWrap(
        val softWrap: Boolean,
    ) : SettingsEvent

    data class SetChatProvider(
        val provider: ChatProvider,
    ) : SettingsEvent

    data class SetChatApiKey(
        val apiKey: String,
    ) : SettingsEvent

    data class SetChatCustomModel(
        val model: String,
    ) : SettingsEvent

    data class SetChatCustomEndpoint(
        val endpoint: String,
    ) : SettingsEvent

    data object FetchModels : SettingsEvent

    data class SelectModel(
        val modelId: String,
    ) : SettingsEvent

    data object OpenOssLicenses : SettingsEvent
}

data class SettingsState(
    val settings: AppearanceSettings = AppearanceSettings.Default,
    val chatSettings: ChatSettings = ChatSettings.Default,
    val availableModels: List<AiModelInfo> = emptyList(),
    val isLoadingModels: Boolean = false,
    val accountInfo: ProviderAccountInfo? = null,
    val modelsErrorMessage: String? = null,
    val appVersion: String = "0.1.0",
    val eventSink: (SettingsEvent) -> Unit = {},
) : CircuitUiState
