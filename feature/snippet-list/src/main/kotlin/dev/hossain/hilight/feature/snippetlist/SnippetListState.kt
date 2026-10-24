package dev.hossain.hilight.feature.snippetlist

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode

enum class SnippetFilter {
    ALL,
    SAVED,
    RECENTS,
}

@Immutable
data class SnippetListState(
    val searchQuery: String = "",
    val selectedFilter: SnippetFilter = SnippetFilter.ALL,
    val selectedLanguage: String? = null,
    val selectedTag: String? = null,
    val snippets: List<Snippet> = emptyList(),
    val availableLanguages: List<String> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val hasSnippets: Boolean = snippets.isNotEmpty(),
    val isLoading: Boolean = false,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val viewMode: SnippetListViewMode = appearanceSettings.snippetListViewMode,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null,
    val eventSink: (SnippetListEvent) -> Unit = {},
) : CircuitUiState

sealed interface SnippetListEvent : CircuitUiEvent {
    data class UpdateSearchQuery(
        val query: String,
    ) : SnippetListEvent

    data class SelectFilter(
        val filter: SnippetFilter,
    ) : SnippetListEvent

    data class SelectLanguage(
        val language: String?,
    ) : SnippetListEvent

    data class SelectTag(
        val tag: String?,
    ) : SnippetListEvent

    data class SnippetClicked(
        val snippetId: Long,
    ) : SnippetListEvent

    data class ToggleSave(
        val snippetId: Long,
        val isSaved: Boolean,
    ) : SnippetListEvent

    data class DeleteSnippet(
        val snippetId: Long,
    ) : SnippetListEvent

    data object RecentBadgeClicked : SnippetListEvent

    data object UndoAction : SnippetListEvent

    data object UndoDelete : SnippetListEvent

    data object DismissSnackbar : SnippetListEvent

    data object ToggleViewMode : SnippetListEvent

    data object CreateSnippetClicked : SnippetListEvent

    data object PasteSnippetClicked : SnippetListEvent

    data object AskAiAssistantClicked : SnippetListEvent

    data object OpenShowcaseClicked : SnippetListEvent

    data object OpenSettingsClicked : SnippetListEvent
}
