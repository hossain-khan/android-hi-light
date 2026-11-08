package dev.hossain.hilight.feature.snippetlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.SnippetNotificationMessages
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private const val TAG = "SnippetList"

private data class SnackbarData(
    val message: String,
    val actionLabel: String? = null,
)

@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetListPresenter(
    navigator: Navigator,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
): SnippetListState {
    val coroutineScope = rememberCoroutineScope()
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(SnippetFilter.ALL) }
    var selectedLanguage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var recentlyDeletedSnippet by remember { mutableStateOf<Snippet?>(null) }
    var recentlyUnsavedSnippetId by remember { mutableStateOf<Long?>(null) }
    var snackbarData by remember { mutableStateOf<SnackbarData?>(null) }

    val snippetFlow: Flow<List<Snippet>> =
        remember(searchQuery, selectedLanguage, selectedTag, selectedFilter) {
            val isSaved =
                when (selectedFilter) {
                    SnippetFilter.ALL -> null
                    SnippetFilter.SAVED -> true
                    SnippetFilter.RECENTS -> false
                }
            when {
                searchQuery.isNotBlank() -> {
                    snippetRepository.search(searchQuery, isSaved = isSaved)
                }

                selectedLanguage != null -> {
                    snippetRepository.filterByLanguage(selectedLanguage!!, isSaved = isSaved)
                }

                selectedTag != null -> {
                    snippetRepository.filterByTag(selectedTag!!, isSaved = isSaved)
                }

                else -> {
                    when (isSaved) {
                        true -> snippetRepository.saved
                        false -> snippetRepository.recents
                        null -> snippetRepository.allSnippets
                    }
                }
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
        selectedFilter = selectedFilter,
        selectedLanguage = selectedLanguage,
        selectedTag = selectedTag,
        snippets = snippets,
        availableLanguages = availableLanguages,
        availableTags = availableTags,
        hasSnippets = baseSnippets.isNotEmpty(),
        isLoading = false,
        appearanceSettings = appearanceSettings,
        snackbarMessage = snackbarData?.message,
        snackbarActionLabel = snackbarData?.actionLabel,
        eventSink = { event ->
            when (event) {
                is SnippetListEvent.UpdateSearchQuery -> {
                    searchQuery = event.query
                }

                is SnippetListEvent.SelectFilter -> {
                    selectedFilter = event.filter
                }

                is SnippetListEvent.SelectLanguage -> {
                    selectedLanguage = event.language
                    if (event.language != null) selectedTag = null
                }

                is SnippetListEvent.SelectTag -> {
                    selectedTag = event.tag
                    if (event.tag != null) selectedLanguage = null
                }

                SnippetListEvent.RecentBadgeClicked -> {
                    snackbarData =
                        SnackbarData(
                            message = SnippetNotificationMessages.RECENTS_EXPLANATION,
                        )
                }

                is SnippetListEvent.SnippetClicked -> {
                    navigator.goTo(SnippetDetailScreen(event.snippetId))
                }

                is SnippetListEvent.ToggleSave -> {
                    coroutineScope.launch {
                        snippetRepository.setSaved(event.snippetId, event.isSaved)
                    }
                    recentlyDeletedSnippet = null
                    if (event.isSaved) {
                        recentlyUnsavedSnippetId = null
                        snackbarData = SnackbarData(message = SnippetNotificationMessages.SAVED_TO_NOTEBOOK)
                    } else {
                        recentlyUnsavedSnippetId = event.snippetId
                        snackbarData =
                            SnackbarData(
                                message = SnippetNotificationMessages.MOVED_TO_RECENTS,
                                actionLabel = "Undo",
                            )
                    }
                }

                is SnippetListEvent.DeleteSnippet -> {
                    android.util.Log.d(TAG, "Presenter received DeleteSnippet: id=${event.snippetId}")
                    val target =
                        snippets.find { it.id == event.snippetId }
                            ?: baseSnippets.find { it.id == event.snippetId }
                    if (target != null) {
                        android.util.Log.d(TAG, "Presenter caching recentlyDeletedSnippet: id=${target.id}, title='${target.title}'")
                        recentlyDeletedSnippet = target
                        recentlyUnsavedSnippetId = null
                        snackbarData =
                            SnackbarData(
                                message = SnippetNotificationMessages.SNIPPET_DELETED,
                                actionLabel = "Undo",
                            )
                        coroutineScope.launch {
                            android.util.Log.d(TAG, "Presenter deleting snippet ${event.snippetId}")
                            snippetRepository.deleteSnippet(event.snippetId)
                        }
                    } else {
                        android.util.Log.w(TAG, "Presenter could not find target snippet ${event.snippetId} to delete")
                    }
                }

                SnippetListEvent.UndoAction,
                SnippetListEvent.UndoDelete,
                -> {
                    when {
                        recentlyDeletedSnippet != null -> {
                            val snippetToRestore = recentlyDeletedSnippet!!
                            android.util.Log.d(TAG, "Presenter restoring snippet ${snippetToRestore.id}")
                            coroutineScope.launch {
                                snippetRepository.restoreSnippet(snippetToRestore)
                            }
                            recentlyDeletedSnippet = null
                            snackbarData = null
                        }

                        recentlyUnsavedSnippetId != null -> {
                            val id = recentlyUnsavedSnippetId!!
                            android.util.Log.d(TAG, "Presenter re-saving snippet $id to notebook")
                            coroutineScope.launch {
                                snippetRepository.setSaved(id, isSaved = true)
                            }
                            recentlyUnsavedSnippetId = null
                            snackbarData = null
                        }

                        else -> {
                            android.util.Log.w(TAG, "Presenter received Undo but no recent delete or unsave action to restore")
                        }
                    }
                }

                SnippetListEvent.DismissSnackbar -> {
                    android.util.Log.d(TAG, "Presenter received DismissSnackbar")
                    snackbarData = null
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
