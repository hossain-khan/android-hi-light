package dev.hossain.hilight.feature.gist.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.GistFileUpdate
import dev.hossain.hilight.core.model.UpdateGistRequest
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@CircuitInject(GistEditorScreen::class, AppScope::class)
@Composable
fun GistEditorPresenter(
    screen: GistEditorScreen,
    navigator: Navigator,
    gistRepository: GistRepository,
    snippetRepository: SnippetRepository,
): GistEditorState {
    val coroutineScope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(false) }
    var files by remember {
        mutableStateOf(listOf(EditableGistFile(filename = "snippet.txt", content = "")))
    }
    var activeFileIndex by remember { mutableStateOf(0) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var originalFilenames by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Seed from existing gist if editing
    LaunchedEffect(screen.gistId) {
        screen.gistId?.let { id ->
            val existing = gistRepository.getGist(id).firstOrNull()
            if (existing != null) {
                description = existing.description ?: ""
                isPublic = existing.isPublic
                if (existing.files.isNotEmpty()) {
                    files = existing.files.map { EditableGistFile(it.filename, it.content) }
                    originalFilenames = existing.files.map { it.filename }.toSet()
                }
            }
        }
    }

    // Seed from snippet if exporting
    LaunchedEffect(screen.initialSnippetId) {
        screen.initialSnippetId?.let { snippetId ->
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
                files = listOf(EditableGistFile(filename = "$safeName.$ext", content = snippet.code))
            }
        }
    }

    return GistEditorState(
        gistId = screen.gistId,
        description = description,
        isPublic = isPublic,
        files = files,
        activeFileIndex = activeFileIndex.coerceIn(0, (files.size - 1).coerceAtLeast(0)),
        isSaving = isSaving,
        errorMessage = errorMessage,
    ) { event ->
        when (event) {
            is GistEditorEvent.UpdateDescription -> {
                description = event.description
            }

            is GistEditorEvent.TogglePublic -> {
                isPublic = event.isPublic
            }

            is GistEditorEvent.SelectFile -> {
                activeFileIndex = event.index
            }

            is GistEditorEvent.UpdateFilename -> {
                if (event.index in files.indices) {
                    val updated = files.toMutableList()
                    updated[event.index] = updated[event.index].copy(filename = event.filename)
                    files = updated
                }
            }

            is GistEditorEvent.UpdateContent -> {
                if (event.index in files.indices) {
                    val updated = files.toMutableList()
                    updated[event.index] = updated[event.index].copy(content = event.content)
                    files = updated
                }
            }

            is GistEditorEvent.AddFile -> {
                val newIndex = files.size + 1
                files = files + EditableGistFile(filename = "snippet$newIndex.txt", content = "")
                activeFileIndex = files.lastIndex
            }

            is GistEditorEvent.RemoveFile -> {
                if (files.size > 1 && event.index in files.indices) {
                    val updated = files.toMutableList()
                    updated.removeAt(event.index)
                    files = updated
                    activeFileIndex = (activeFileIndex - 1).coerceAtLeast(0)
                }
            }

            is GistEditorEvent.SaveClicked -> {
                if (files.any { it.filename.isBlank() }) {
                    errorMessage = "All files must have a filename"
                    return@GistEditorState
                }

                isSaving = true
                errorMessage = null

                coroutineScope.launch {
                    val currentGistId = screen.gistId
                    val result =
                        if (currentGistId != null) {
                            val fileUpdates = mutableMapOf<String, GistFileUpdate?>()
                            files.forEach { file ->
                                fileUpdates[file.filename] = GistFileUpdate(content = file.content)
                            }
                            val currentNames = files.map { it.filename }.toSet()
                            val deletedNames = originalFilenames - currentNames
                            deletedNames.forEach { deletedName ->
                                fileUpdates[deletedName] = null
                            }

                            gistRepository.updateGist(
                                gistId = currentGistId,
                                request = UpdateGistRequest(description = description, files = fileUpdates),
                            )
                        } else {
                            val fileMap = files.associate { it.filename to it.content }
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
