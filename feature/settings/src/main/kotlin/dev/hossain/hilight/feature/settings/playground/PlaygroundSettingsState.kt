package dev.hossain.hilight.feature.settings.playground

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundSettings

sealed interface PlaygroundSettingsEvent : CircuitUiEvent {
    data class ToggleEnabled(
        val enabled: Boolean,
    ) : PlaygroundSettingsEvent

    data object ConfirmDisclaimer : PlaygroundSettingsEvent

    data object DismissDisclaimer : PlaygroundSettingsEvent

    data object RetryLoadAttributions : PlaygroundSettingsEvent

    data object NavigateBack : PlaygroundSettingsEvent
}

data class PlaygroundSettingsState(
    val playgroundSettings: PlaygroundSettings = PlaygroundSettings.Default,
    val attributions: PlaygroundAttributions = PlaygroundAttributions.DEFAULT_ATTRIBUTIONS,
    val isLoadingAttributions: Boolean = false,
    val showDisclaimerDialog: Boolean = false,
    val eventSink: (PlaygroundSettingsEvent) -> Unit = {},
) : CircuitUiState
