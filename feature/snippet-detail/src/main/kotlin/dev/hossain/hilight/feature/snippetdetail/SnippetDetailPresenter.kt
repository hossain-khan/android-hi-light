package dev.hossain.hilight.feature.snippetdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.SnippetNotificationMessages
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.launch

private data class SnackbarData(
    val message: String,
    val actionLabel: String? = null,
)

@AssistedInject
class SnippetDetailPresenter(
    @Assisted private val screen: SnippetDetailScreen,
    @Assisted private val navigator: Navigator,
    private val snippetRepository: SnippetRepository,
    private val settingsRepository: SettingsRepository,
    private val playgroundRepository: PlaygroundRepository,
) : Presenter<SnippetDetailState> {
    @CircuitInject(SnippetDetailScreen::class, AppScope::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            screen: SnippetDetailScreen,
            navigator: Navigator,
        ): SnippetDetailPresenter
    }

    @Composable
    override fun present(): SnippetDetailState {
        val scope = rememberCoroutineScope()
        var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
        var snackbarData by remember { mutableStateOf<SnackbarData?>(null) }
        var isExecutingCode by remember { mutableStateOf(false) }
        var executionResult by remember { mutableStateOf<PlaygroundExecutionResult?>(null) }
        var showOutputSheet by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(screen.id) {
            snippetRepository.markViewed(screen.id)
        }

        val playgroundSettings by playgroundRepository.playgroundSettings.collectAsState(
            initial = PlaygroundSettings.Default,
        )
        val snippet by snippetRepository.getSnippet(screen.id).collectAsState(initial = null)
        val settings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
        val effectiveLanguage = snippet?.language ?: snippet?.detectedLanguage

        var attributions by remember { mutableStateOf(PlaygroundAttributions.DEFAULT_ATTRIBUTIONS) }
        LaunchedEffect(playgroundSettings.isEnabled) {
            if (playgroundSettings.isEnabled) {
                val fetched = playgroundRepository.getAttributions()
                if (fetched != attributions) {
                    attributions = fetched
                }
            }
        }
        val matchedAttribution = attributions.findForLanguage(effectiveLanguage)
        val isPlaygroundSupported =
            playgroundSettings.isEnabled &&
                (playgroundRepository.isLanguageSupported(effectiveLanguage) || matchedAttribution != null)

        return SnippetDetailState(
            snippet = snippet,
            isLoading = snippet == null,
            appearanceSettings = settings,
            showDeleteConfirmation = showDeleteConfirmation,
            snackbarMessage = snackbarData?.message,
            snackbarActionLabel = snackbarData?.actionLabel,
            isPlaygroundSupported = isPlaygroundSupported,
            isExecutingCode = isExecutingCode,
            executionResult = executionResult,
            showOutputSheet = showOutputSheet,
            attributionNotice = matchedAttribution?.attributionNotice,
            upstreamUrl = matchedAttribution?.upstreamUrl,
            eventSink = { event ->
                when (event) {
                    is SnippetDetailEvent.RunCode -> {
                        val currentSnippet = snippet
                        val lang = effectiveLanguage
                        if (currentSnippet != null && lang != null && !isExecutingCode) {
                            if (!playgroundRepository.isNetworkOnline()) {
                                snackbarData =
                                    SnackbarData(
                                        message = "Cannot run code while offline. Check your internet connection.",
                                    )
                            } else {
                                showOutputSheet = true
                                isExecutingCode = true
                                executionResult = null
                                scope.launch {
                                    executionResult =
                                        playgroundRepository.executeCode(
                                            code = currentSnippet.code,
                                            language = lang,
                                            bypassCache = event.bypassCache,
                                        )
                                    isExecutingCode = false
                                }
                            }
                        }
                    }

                    SnippetDetailEvent.DismissOutputSheet -> {
                        showOutputSheet = false
                    }

                    SnippetDetailEvent.ToggleSaved -> {
                        scope.launch {
                            snippet?.let {
                                val nextSaved = !it.isSaved
                                snippetRepository.setSaved(it.id, nextSaved)
                                if (nextSaved) {
                                    snackbarData = SnackbarData(message = SnippetNotificationMessages.SAVED_TO_NOTEBOOK)
                                } else {
                                    snackbarData =
                                        SnackbarData(
                                            message = SnippetNotificationMessages.MOVED_TO_RECENTS,
                                            actionLabel = "Undo",
                                        )
                                }
                            }
                        }
                    }

                    SnippetDetailEvent.UndoToggleSaved -> {
                        scope.launch {
                            snippet?.let {
                                snippetRepository.setSaved(it.id, isSaved = true)
                                snackbarData = null
                            }
                        }
                    }

                    SnippetDetailEvent.RecentBadgeClicked -> {
                        snackbarData =
                            SnackbarData(
                                message = SnippetNotificationMessages.RECENTS_EXPLANATION,
                            )
                    }

                    SnippetDetailEvent.DismissSnackbar -> {
                        snackbarData = null
                    }

                    SnippetDetailEvent.EditSnippet -> {
                        navigator.goTo(SnippetEditorScreen(id = screen.id))
                    }

                    SnippetDetailEvent.ExportToGist -> {
                        navigator.goTo(GistEditorScreen(initialSnippetId = screen.id))
                    }

                    SnippetDetailEvent.AskAi -> {
                        snippet?.let { current ->
                            navigator.goTo(
                                ChatScreen(
                                    initialCode = current.code,
                                    initialLanguage = current.language ?: current.detectedLanguage,
                                    initialTitle = current.title,
                                ),
                            )
                        }
                    }

                    SnippetDetailEvent.RequestDelete -> {
                        showDeleteConfirmation = true
                    }

                    SnippetDetailEvent.DismissDeleteDialog -> {
                        showDeleteConfirmation = false
                    }

                    SnippetDetailEvent.ConfirmDelete -> {
                        showDeleteConfirmation = false
                        scope.launch {
                            snippetRepository.deleteSnippet(screen.id)
                            navigator.pop()
                        }
                    }

                    SnippetDetailEvent.NavigateBack -> {
                        navigator.pop()
                    }
                }
            },
        )
    }
}
