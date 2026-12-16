package dev.hossain.hilight.feature.gist.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(GistDetailScreen::class, AppScope::class)
@Composable
fun GistDetailPresenter(
    screen: GistDetailScreen,
    navigator: Navigator,
    gistRepository: GistRepository,
    settingsRepository: SettingsRepository,
): GistDetailState {
    val coroutineScope = rememberCoroutineScope()
    val gist by gistRepository.getGist(screen.gistId).collectAsState(initial = null)
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)

    var selectedFileIndex by rememberSaveable { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(screen.gistId) {
        if (gist == null || gist?.files?.any { it.content.isBlank() } == true) {
            isLoading = true
            gistRepository.fetchGistDetail(screen.gistId)
            isLoading = false
        }
    }

    return GistDetailState(
        gistId = screen.gistId,
        gist = gist,
        selectedFileIndex = selectedFileIndex,
        isLoading = isLoading,
        isImporting = isImporting,
        isDeleting = isDeleting,
        message = message,
        appearanceSettings = appearanceSettings,
    ) { event ->
        when (event) {
            is GistDetailEvent.SelectFile -> {
                selectedFileIndex = event.index
            }

            is GistDetailEvent.ImportActiveFileToNotebook -> {
                val currentGist = gist ?: return@GistDetailState
                val activeFile = currentGist.files.getOrNull(selectedFileIndex) ?: return@GistDetailState
                isImporting = true
                coroutineScope.launch {
                    val result = gistRepository.importGistFileToSnippet(currentGist.id, activeFile.filename)
                    isImporting = false
                    result.fold(
                        onSuccess = { snippet ->
                            message = "Imported '${snippet.title}' to local notebook!"
                        },
                        onFailure = { error ->
                            message = error.localizedMessage ?: "Failed to import file"
                        },
                    )
                }
            }

            is GistDetailEvent.ImportAllFilesToNotebook -> {
                val currentGist = gist ?: return@GistDetailState
                isImporting = true
                coroutineScope.launch {
                    val result = gistRepository.importAllGistFilesToSnippets(currentGist.id)
                    isImporting = false
                    result.fold(
                        onSuccess = { list ->
                            message = "Imported ${list.size} snippets to local notebook!"
                        },
                        onFailure = { error ->
                            message = error.localizedMessage ?: "Failed to import files"
                        },
                    )
                }
            }

            is GistDetailEvent.EditGistClicked -> {
                navigator.goTo(GistEditorScreen(gistId = screen.gistId))
            }

            is GistDetailEvent.AskAiClicked -> {
                val currentGist = gist ?: return@GistDetailState
                val activeFile =
                    currentGist.files.getOrNull(selectedFileIndex)
                        ?: currentGist.files.firstOrNull()
                        ?: return@GistDetailState
                if (activeFile.content.isNotBlank()) {
                    navigator.goTo(
                        ChatScreen(
                            initialCode = activeFile.content,
                            initialLanguage = activeFile.language?.lowercase(),
                            initialTitle = activeFile.filename,
                        ),
                    )
                }
            }

            is GistDetailEvent.DeleteGistClicked -> {
                isDeleting = true
                coroutineScope.launch {
                    val result = gistRepository.deleteGist(screen.gistId)
                    isDeleting = false
                    result.fold(
                        onSuccess = {
                            navigator.pop()
                        },
                        onFailure = { error ->
                            message = error.localizedMessage ?: "Failed to delete gist"
                        },
                    )
                }
            }

            is GistDetailEvent.NavigateBack -> {
                navigator.pop()
            }

            is GistDetailEvent.DismissMessage -> {
                message = null
            }
        }
    }
}
