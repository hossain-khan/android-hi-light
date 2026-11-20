package dev.hossain.hilight.feature.gist.editor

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
import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.GistFileUpdate
import dev.hossain.hilight.core.model.UpdateGistRequest
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.Serializable

@CircuitInject(GistEditorScreen::class, AppScope::class)
@Composable
fun GistEditorPresenter(
    screen: GistEditorScreen,
    navigator: Navigator,
    gistRepository: GistRepository,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
): GistEditorState {
    val coroutineScope = rememberCoroutineScope()
    var isLoaded by rememberSaveable { mutableStateOf(screen.gistId == null && screen.initialSnippetId == null) }

    var description by rememberSaveable { mutableStateOf("") }
    var isPublic by rememberSaveable { mutableStateOf(false) }
    var editorFiles by rememberSaveable { mutableStateOf(EditorFilesState()) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var originalFilenames by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Seed from existing gist if editing
    LaunchedEffect(screen.gistId) {
        screen.gistId?.let { id ->
            if (!isLoaded) {
                val existing = gistRepository.getGist(id).firstOrNull()
                if (existing != null) {
                    description = existing.description ?: ""
                    isPublic = existing.isPublic
                    if (existing.files.isNotEmpty()) {
                        val initialFiles = existing.files.map { EditableGistFile(it.filename, it.content) }
                        editorFiles = EditorFilesState(files = initialFiles, activeFileIndex = 0)
                        originalFilenames = existing.files.map { it.filename }.toSet()
                    }
                    isLoaded = true
                }
            }
        }
    }

    // Seed from snippet if exporting
    LaunchedEffect(screen.initialSnippetId) {
        screen.initialSnippetId?.let { snippetId ->
            if (!isLoaded) {
                val snippet = snippetRepository.getSnippetSync(snippetId)
                if (snippet != null) {
                    description = snippet.title
                    val ext =
                        when (snippet.language?.lowercase()) {
                            "kotlin" -> "kt"
                            "python" -> "py"
                            "javascript", "js" -> "js"
                            "json" -> "json"
                            else -> "txt"
                        }
                    val safeName =
                        snippet.title
                            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                            .trim('_')
                            .ifBlank { "snippet" }
                    val initialFiles = listOf(EditableGistFile(filename = "$safeName.$ext", content = snippet.code))
                    editorFiles = EditorFilesState(files = initialFiles, activeFileIndex = 0)
                    isLoaded = true
                }
            }
        }
    }

    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)

    return GistEditorState(
        gistId = screen.gistId,
        description = description,
        isPublic = isPublic,
        files = editorFiles.files,
        activeFileIndex = editorFiles.activeFileIndex,
        isSaving = isSaving,
        errorMessage = errorMessage,
        appearanceSettings = appearanceSettings,
    ) { event ->
        when (event) {
            is GistEditorEvent.UpdateDescription -> {
                description = event.description
            }

            is GistEditorEvent.TogglePublic -> {
                isPublic = event.isPublic
            }

            is GistEditorEvent.SelectFile -> {
                editorFiles = editorFiles.copy(activeFileIndex = event.index.coerceIn(0, editorFiles.files.lastIndex))
            }

            is GistEditorEvent.UpdateFilename -> {
                if (event.index in editorFiles.files.indices) {
                    val updated = editorFiles.files.toMutableList()
                    updated[event.index] = updated[event.index].copy(filename = event.filename)
                    editorFiles = editorFiles.copy(files = updated)
                }
            }

            is GistEditorEvent.UpdateContent -> {
                if (event.index in editorFiles.files.indices) {
                    val updated = editorFiles.files.toMutableList()
                    updated[event.index] = updated[event.index].copy(content = event.content)
                    editorFiles = editorFiles.copy(files = updated)
                }
            }

            is GistEditorEvent.AddFile -> {
                val newIndex = editorFiles.files.size + 1
                val newFiles = editorFiles.files + EditableGistFile(filename = "snippet$newIndex.txt", content = "")
                editorFiles = EditorFilesState(files = newFiles, activeFileIndex = newFiles.lastIndex)
            }

            is GistEditorEvent.RemoveFile -> {
                if (editorFiles.files.size > 1 && event.index in editorFiles.files.indices) {
                    val newFiles = editorFiles.files.toMutableList().apply { removeAt(event.index) }
                    editorFiles =
                        EditorFilesState(
                            files = newFiles,
                            activeFileIndex = (editorFiles.activeFileIndex - 1).coerceIn(0, newFiles.lastIndex),
                        )
                }
            }

            is GistEditorEvent.SaveClicked -> {
                if (editorFiles.files.any { it.filename.isBlank() }) {
                    errorMessage = "All files must have a filename"
                    return@GistEditorState
                }

                if (editorFiles.files.all { it.content.isBlank() }) {
                    errorMessage = "At least one file must contain non-empty code."
                    return@GistEditorState
                }

                isSaving = true
                errorMessage = null

                coroutineScope.launch {
                    val currentGistId = screen.gistId
                    val result =
                        if (currentGistId != null) {
                            val fileUpdates = mutableMapOf<String, GistFileUpdate?>()
                            editorFiles.files.forEach { file ->
                                fileUpdates[file.filename] = GistFileUpdate(content = file.content)
                            }
                            val currentNames = editorFiles.files.map { it.filename }.toSet()
                            val deletedNames = originalFilenames - currentNames
                            deletedNames.forEach { deletedName ->
                                fileUpdates[deletedName] = null
                            }

                            gistRepository.updateGist(
                                gistId = currentGistId,
                                request = UpdateGistRequest(description = description, files = fileUpdates),
                            )
                        } else {
                            val fileMap = editorFiles.files.associate { it.filename to it.content }
                            gistRepository.createGist(
                                CreateGistRequest(description = description, isPublic = isPublic, files = fileMap),
                            )
                        }

                    isSaving = false
                    result.fold(
                        onSuccess = {
                            navigator.pop()
                        },
                        onFailure = { error ->
                            errorMessage = error.localizedMessage ?: "Failed to save Gist"
                        },
                    )
                }
            }

            is GistEditorEvent.NavigateBack -> {
                navigator.pop()
            }

            is GistEditorEvent.DismissError -> {
                errorMessage = null
            }
        }
    }
}

private data class EditorFilesState(
    val files: List<EditableGistFile> = listOf(EditableGistFile(filename = "snippet.txt", content = "")),
    val activeFileIndex: Int = 0,
) : Serializable
