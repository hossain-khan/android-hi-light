package dev.hossain.hilight.feature.gist.editor

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import java.io.Serializable

@Immutable
data class GistEditorState(
    val gistId: String? = null,
    val description: String = "",
    val isPublic: Boolean = false,
    val files: List<EditableGistFile> = listOf(EditableGistFile(filename = "snippet.txt", content = "")),
    val activeFileIndex: Int = 0,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val eventSink: (GistEditorEvent) -> Unit = {},
) : CircuitUiState

data class EditableGistFile(
    val filename: String,
    val content: String,
) : Serializable

sealed interface GistEditorEvent : CircuitUiEvent {
    data class UpdateDescription(
        val description: String,
    ) : GistEditorEvent

    data class TogglePublic(
        val isPublic: Boolean,
    ) : GistEditorEvent

    data class SelectFile(
        val index: Int,
    ) : GistEditorEvent

    data class UpdateFilename(
        val index: Int,
        val filename: String,
    ) : GistEditorEvent

    data class UpdateContent(
        val index: Int,
        val content: String,
    ) : GistEditorEvent

    data object AddFile : GistEditorEvent

    data class RemoveFile(
        val index: Int,
    ) : GistEditorEvent

    data object SaveClicked : GistEditorEvent

    data object NavigateBack : GistEditorEvent

    data object DismissError : GistEditorEvent
}
