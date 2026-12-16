package dev.hossain.hilight.feature.gist.detail

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Gist

@Immutable
data class GistDetailState(
    val gistId: String,
    val gist: Gist? = null,
    val selectedFileIndex: Int = 0,
    val isLoading: Boolean = false,
    val isImporting: Boolean = false,
    val isDeleting: Boolean = false,
    val message: String? = null,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val eventSink: (GistDetailEvent) -> Unit = {},
) : CircuitUiState

sealed interface GistDetailEvent : CircuitUiEvent {
    data class SelectFile(
        val index: Int,
    ) : GistDetailEvent

    data object ImportActiveFileToNotebook : GistDetailEvent

    data object ImportAllFilesToNotebook : GistDetailEvent

    data object EditGistClicked : GistDetailEvent

    data object AskAiClicked : GistDetailEvent

    data object DeleteGistClicked : GistDetailEvent

    data object NavigateBack : GistDetailEvent

    data object DismissMessage : GistDetailEvent
}
