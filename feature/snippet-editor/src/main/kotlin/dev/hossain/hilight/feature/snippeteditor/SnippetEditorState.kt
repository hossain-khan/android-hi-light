package dev.hossain.hilight.feature.snippeteditor

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.PlaygroundExecutionResult

@Immutable
data class SnippetEditorState(
    val id: Long? = null,
    val title: String = "",
    val code: String = "",
    val language: String = "",
    val tags: List<String> = emptyList(),
    val isDirty: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val showLanguagePicker: Boolean = false,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val isPlaygroundSupported: Boolean = false,
    val isExecutingCode: Boolean = false,
    val executionResult: PlaygroundExecutionResult? = null,
    val showOutputSheet: Boolean = false,
    val attributionNotice: String? = null,
    val upstreamUrl: String? = null,
    val snackbarMessage: String? = null,
    val eventSink: (SnippetEditorEvent) -> Unit,
) : CircuitUiState

sealed interface SnippetEditorEvent : CircuitUiEvent {
    data class RunCode(
        val bypassCache: Boolean = false,
    ) : SnippetEditorEvent

    data object DismissOutputSheet : SnippetEditorEvent

    data object DismissSnackbar : SnippetEditorEvent

    data class TitleChanged(
        val title: String,
    ) : SnippetEditorEvent

    data class CodeChanged(
        val code: String,
    ) : SnippetEditorEvent

    data class LanguageSelected(
        val language: String,
    ) : SnippetEditorEvent

    data object OpenLanguagePicker : SnippetEditorEvent

    data object DismissLanguagePicker : SnippetEditorEvent

    data class AddTag(
        val tag: String,
    ) : SnippetEditorEvent

    data class RemoveTag(
        val tag: String,
    ) : SnippetEditorEvent

    data object SaveSnippet : SnippetEditorEvent

    data object AskAi : SnippetEditorEvent

    data object NavigateBack : SnippetEditorEvent

    data object DismissDiscardDialog : SnippetEditorEvent

    data object ConfirmDiscard : SnippetEditorEvent
}
