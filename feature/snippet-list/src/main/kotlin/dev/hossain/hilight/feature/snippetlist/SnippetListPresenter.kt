package dev.hossain.hilight.feature.snippetlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListPresenter(
    navigator: Navigator,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
): SnippetListState {
    val coroutineScope = rememberCoroutineScope()
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
    var searchQuery by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var recentlyDeletedSnippet by remember { mutableStateOf<Snippet?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val snippetFlow: Flow<List<Snippet>> =
        remember(searchQuery, selectedLanguage, selectedTag) {
            when {
                searchQuery.isNotBlank() -> snippetRepository.search(searchQuery)
                selectedLanguage != null -> snippetRepository.filterByLanguage(selectedLanguage!!)
                selectedTag != null -> snippetRepository.filterByTag(selectedTag!!)
                else -> snippetRepository.allSnippets
            }
        }

    val snippets by snippetFlow.collectAsState(initial = emptyList())
    val baseSnippets by snippetRepository.allSnippets.collectAsState(initial = emptyList())

    val availableLanguages =
        remember(baseSnippets) {
            baseSnippets
                .mapNotNull { it.language }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }
    val availableTags =
        remember(baseSnippets) {
            baseSnippets
                .flatMap { it.tags.map { tag -> tag.name } }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }

    return SnippetListState(
        searchQuery = searchQuery,
        selectedLanguage = selectedLanguage,
        selectedTag = selectedTag,
        snippets = snippets,
        availableLanguages = availableLanguages,
        availableTags = availableTags,
        hasSnippets = baseSnippets.isNotEmpty(),
        isLoading = false,
        appearanceSettings = appearanceSettings,
        snackbarMessage = snackbarMessage,
        eventSink = { event ->
            when (event) {
                is SnippetListEvent.UpdateSearchQuery -> {
                    searchQuery = event.query
                }

                is SnippetListEvent.SelectLanguage -> {
                    selectedLanguage = event.language
                    if (event.language != null) selectedTag = null
                }

                is SnippetListEvent.SelectTag -> {
                    selectedTag = event.tag
                    if (event.tag != null) selectedLanguage = null
                }

                is SnippetListEvent.SnippetClicked -> {
                    navigator.goTo(SnippetDetailScreen(event.snippetId))
                }

                is SnippetListEvent.ToggleSave -> {
                    coroutineScope.launch {
                        snippetRepository.setSaved(event.snippetId, event.isSaved)
                    }
                }

                is SnippetListEvent.DeleteSnippet -> {
                    val target =
                        snippets.find { it.id == event.snippetId }
                            ?: baseSnippets.find { it.id == event.snippetId }
                    if (target != null) {
                        recentlyDeletedSnippet = target
                        snackbarMessage = "Snippet deleted"
                        coroutineScope.launch {
                            snippetRepository.deleteSnippet(event.snippetId)
                        }
                    }
                }

                SnippetListEvent.UndoDelete -> {
                    recentlyDeletedSnippet?.let { snippetToRestore ->
                        coroutineScope.launch {
                            snippetRepository.restoreSnippet(snippetToRestore)
                        }
                        recentlyDeletedSnippet = null
                        snackbarMessage = null
                    }
                }

                SnippetListEvent.DismissSnackbar -> {
                    snackbarMessage = null
                }

                is SnippetListEvent.ToggleViewMode -> {
                    coroutineScope.launch {
                        val currentMode = appearanceSettings.snippetListViewMode
                        val nextMode =
                            if (currentMode == SnippetListViewMode.CARDS) {
                                SnippetListViewMode.COMPACT
                            } else {
                                SnippetListViewMode.CARDS
                            }
                        settingsRepository.setSnippetListViewMode(nextMode)
                    }
                }

                is SnippetListEvent.CreateSnippetClicked -> {
                    navigator.goTo(SnippetEditorScreen())
                }

                is SnippetListEvent.PasteSnippetClicked -> {
                    navigator.goTo(SnippetEditorScreen())
                }

                is SnippetListEvent.AskAiAssistantClicked -> {
                    navigator.goTo(ChatScreen)
                }

                is SnippetListEvent.OpenShowcaseClicked -> {
                    navigator.goTo(ShowcaseScreen)
                }

                is SnippetListEvent.OpenSettingsClicked -> {
                    navigator.goTo(SettingsScreen)
                }
            }
        },
    )
}
