package dev.hossain.hilight.feature.settings

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.PlaygroundSettings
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

    data class SetThemePair(
        val lightThemeId: String,
        val darkThemeId: String,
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

    data object OpenAiTutorSettings : SettingsEvent

    data object OpenPlaygroundSettings : SettingsEvent

    data object OpenShowcase : SettingsEvent

    data object OpenGists : SettingsEvent

    data object NavigateBack : SettingsEvent
}

data class SettingsState(
    val settings: AppearanceSettings = AppearanceSettings.Default,
    val chatSettings: ChatSettings = ChatSettings.Default,
    val playgroundSettings: PlaygroundSettings = PlaygroundSettings.Default,
    val gitHubAuthState: dev.hossain.hilight.core.model.GitHubAuthState = dev.hossain.hilight.core.model.GitHubAuthState.Unauthenticated,
    val appVersion: String = "0.9.0 (debug)",
    val eventSink: (SettingsEvent) -> Unit = {},
) : CircuitUiState
