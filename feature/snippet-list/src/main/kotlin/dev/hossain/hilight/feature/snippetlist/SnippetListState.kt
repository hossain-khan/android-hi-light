package dev.hossain.hilight.feature.snippetlist

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet

enum class SnippetSection {
    RECENTS,
    SAVED,
}

@Immutable
data class SnippetListState(
    val selectedSection: SnippetSection = SnippetSection.RECENTS,
    val searchQuery: String = "",
    val selectedLanguage: String? = null,
    val selectedTag: String? = null,
    val snippets: List<Snippet> = emptyList(),
    val availableLanguages: List<String> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val eventSink: (SnippetListEvent) -> Unit = {},
) : CircuitUiState

sealed interface SnippetListEvent : CircuitUiEvent {
    data class SelectSection(
        val section: SnippetSection,
    ) : SnippetListEvent

    data class UpdateSearchQuery(
        val query: String,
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

    data object CreateSnippetClicked : SnippetListEvent

    data object PasteSnippetClicked : SnippetListEvent

    data object AskAiAssistantClicked : SnippetListEvent

    data object OpenGistsClicked : SnippetListEvent
}
