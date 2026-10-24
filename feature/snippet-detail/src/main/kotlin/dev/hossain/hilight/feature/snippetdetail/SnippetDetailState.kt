package dev.hossain.hilight.feature.snippetdetail

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet

data class SnippetDetailState(
    val snippet: Snippet? = null,
    val isLoading: Boolean = false,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val showDeleteConfirmation: Boolean = false,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null,
    val eventSink: (SnippetDetailEvent) -> Unit = {},
) : CircuitUiState

sealed interface SnippetDetailEvent : CircuitUiEvent {
    data object ToggleSaved : SnippetDetailEvent

    data object UndoToggleSaved : SnippetDetailEvent

    data object RecentBadgeClicked : SnippetDetailEvent

    data object DismissSnackbar : SnippetDetailEvent

    data object EditSnippet : SnippetDetailEvent

    data object RequestDelete : SnippetDetailEvent

    data object DismissDeleteDialog : SnippetDetailEvent

    data object ConfirmDelete : SnippetDetailEvent

    data object ExportToGist : SnippetDetailEvent

    data object NavigateBack : SnippetDetailEvent

    data class LanguageAutoDetected(
        val language: String,
    ) : SnippetDetailEvent
}
