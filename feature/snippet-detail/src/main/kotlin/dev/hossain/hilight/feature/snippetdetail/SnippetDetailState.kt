package dev.hossain.hilight.feature.snippetdetail

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.Snippet

data class SnippetDetailState(
    val snippet: Snippet? = null,
    val isLoading: Boolean = false,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val showDeleteConfirmation: Boolean = false,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null,
    val isPlaygroundSupported: Boolean = false,
    val isExecutingCode: Boolean = false,
    val executionResult: PlaygroundExecutionResult? = null,
    val showOutputSheet: Boolean = false,
    val attributionNotice: String? = null,
    val upstreamUrl: String? = null,
    val eventSink: (SnippetDetailEvent) -> Unit = {},
) : CircuitUiState

sealed interface SnippetDetailEvent : CircuitUiEvent {
    data class RunCode(
        val bypassCache: Boolean = false,
    ) : SnippetDetailEvent

    data object DismissOutputSheet : SnippetDetailEvent

    data object ToggleSaved : SnippetDetailEvent

    data object UndoToggleSaved : SnippetDetailEvent

    data object RecentBadgeClicked : SnippetDetailEvent

    data object DismissSnackbar : SnippetDetailEvent

    data object EditSnippet : SnippetDetailEvent

    data object RequestDelete : SnippetDetailEvent

    data object DismissDeleteDialog : SnippetDetailEvent

    data object ConfirmDelete : SnippetDetailEvent

    data object ExportToGist : SnippetDetailEvent

    data object AskAi : SnippetDetailEvent

    data object NavigateBack : SnippetDetailEvent
}
