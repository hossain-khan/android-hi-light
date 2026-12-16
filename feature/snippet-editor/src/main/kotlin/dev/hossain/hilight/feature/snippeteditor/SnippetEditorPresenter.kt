package dev.hossain.hilight.feature.snippeteditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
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
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.launch

@AssistedInject
class SnippetEditorPresenter(
    @Assisted private val screen: SnippetEditorScreen,
    @Assisted private val navigator: Navigator,
    private val snippetRepository: SnippetRepository,
    private val settingsRepository: SettingsRepository,
    private val playgroundRepository: PlaygroundRepository,
) : Presenter<SnippetEditorState> {
    @CircuitInject(SnippetEditorScreen::class, AppScope::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            screen: SnippetEditorScreen,
            navigator: Navigator,
        ): SnippetEditorPresenter
    }

    @Composable
    override fun present(): SnippetEditorState {
        val scope = rememberCoroutineScope()
        val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
        var isLoaded by rememberSaveable { mutableStateOf(screen.id == null) }
        var initialSnippet by remember { mutableStateOf<Snippet?>(null) }

        var title by rememberSaveable { mutableStateOf("") }
        var code by rememberSaveable { mutableStateOf(screen.seedCode.orEmpty()) }
        var language by rememberSaveable {
            mutableStateOf(if (screen.id == null && screen.seedCode == null) "plaintext" else "")
        }
        var tags by rememberSaveable { mutableStateOf(emptyList<String>()) }
        var isSaving by remember { mutableStateOf(false) }
        var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
        var showLanguagePicker by rememberSaveable { mutableStateOf(false) }
        var isExecutingCode by remember { mutableStateOf(false) }
        var executionResult by remember { mutableStateOf<PlaygroundExecutionResult?>(null) }
        var showOutputSheet by rememberSaveable { mutableStateOf(false) }
        var snackbarMessage by remember { mutableStateOf<String?>(null) }

        val playgroundSettings by playgroundRepository.playgroundSettings.collectAsState(
            initial = PlaygroundSettings.Default,
        )
        var attributions by remember { mutableStateOf(PlaygroundAttributions.DEFAULT_ATTRIBUTIONS) }
        LaunchedEffect(playgroundSettings.isEnabled) {
            if (playgroundSettings.isEnabled) {
                val fetched = playgroundRepository.getAttributions()
                if (fetched != attributions) {
                    attributions = fetched
                }
            }
        }
        val matchedAttribution = attributions.findForLanguage(language)
        val isPlaygroundSupported =
            playgroundSettings.isEnabled &&
                (playgroundRepository.isLanguageSupported(language) || matchedAttribution != null)

        val screenId = screen.id
        val seedCode = screen.seedCode

        // When editing existing snippet, load it once
        LaunchedEffect(screenId) {
            if (screenId != null && initialSnippet == null) {
                val loaded = snippetRepository.getSnippetSync(screenId)
                if (loaded != null) {
                    initialSnippet = loaded
                    if (!isLoaded) {
                        title = loaded.title
                        code = loaded.code
                        language = loaded.language ?: loaded.detectedLanguage ?: "plaintext"
                        tags = normalizeTags(loaded.tags.map { it.name })
                        isLoaded = true
                    }
                }
            }
        }

        // When seeded with code without explicit language, initialize to plaintext
        LaunchedEffect(seedCode) {
            if (seedCode != null && language.isEmpty()) {
                language = "plaintext"
            }
        }

        val isDirty =
            when {
                seedCode != null -> {
                    true
                }

                screenId != null -> {
                    val initial = initialSnippet
                    initial != null && (
                        title != initial.title ||
                            code != initial.code ||
                            language != (initial.language ?: initial.detectedLanguage ?: "plaintext") ||
                            tags != normalizeTags(initial.tags.map { it.name })
                    )
                }

                else -> {
                    title.isNotBlank() || code.isNotBlank() || tags.isNotEmpty()
                }
            }

        return SnippetEditorState(
            id = screen.id,
            title = title,
            code = code,
            language = language,
            tags = tags,
            isDirty = isDirty,
            isSaving = isSaving,
            isLoading = !isLoaded,
            showDiscardDialog = showDiscardDialog,
            showLanguagePicker = showLanguagePicker,
            appearanceSettings = appearanceSettings,
            isPlaygroundSupported = isPlaygroundSupported,
            isExecutingCode = isExecutingCode,
            executionResult = executionResult,
            showOutputSheet = showOutputSheet,
            attributionNotice = matchedAttribution?.attributionNotice,
            upstreamUrl = matchedAttribution?.upstreamUrl,
            snackbarMessage = snackbarMessage,
            eventSink = { event ->
                when (event) {
                    is SnippetEditorEvent.RunCode -> {
                        if (code.isNotBlank() && isPlaygroundSupported && !isExecutingCode) {
                            if (!playgroundRepository.isNetworkOnline()) {
                                snackbarMessage = "Cannot run code while offline. Check your internet connection."
                            } else {
                                showOutputSheet = true
                                isExecutingCode = true
                                executionResult = null
                                scope.launch {
                                    executionResult =
                                        playgroundRepository.executeCode(
                                            code = code,
                                            language = language,
                                            bypassCache = event.bypassCache,
                                        )
                                    isExecutingCode = false
                                }
                            }
                        }
                    }

                    SnippetEditorEvent.DismissSnackbar -> {
                        snackbarMessage = null
                    }

                    SnippetEditorEvent.DismissOutputSheet -> {
                        showOutputSheet = false
                    }

                    is SnippetEditorEvent.TitleChanged -> {
                        title = event.title
                    }

                    is SnippetEditorEvent.CodeChanged -> {
                        code = event.code
                    }

                    is SnippetEditorEvent.LanguageSelected -> {
                        Snapshot.withMutableSnapshot {
                            language = event.language
                            showLanguagePicker = false
                        }
                    }

                    SnippetEditorEvent.OpenLanguagePicker -> {
                        showLanguagePicker = true
                    }

                    SnippetEditorEvent.DismissLanguagePicker -> {
                        showLanguagePicker = false
                    }

                    is SnippetEditorEvent.AddTag -> {
                        val candidateTags = normalizeTags(listOf(event.tag))
                        val currentNormalized = tags.map { it.lowercase() }.toSet()
                        val toAdd = candidateTags.filter { it.lowercase() !in currentNormalized }
                        if (toAdd.isNotEmpty()) {
                            tags = tags + toAdd
                        }
                    }

                    is SnippetEditorEvent.RemoveTag -> {
                        val normalized = event.tag.trim().trimStart('#')
                        tags = tags.filterNot { it.trim().trimStart('#').equals(normalized, ignoreCase = true) }
                    }

                    SnippetEditorEvent.SaveSnippet -> {
                        if (!isSaving) {
                            isSaving = true
                            scope.launch {
                                val effectiveTitle = title.trim().ifBlank { "Untitled" }
                                val effectiveLanguage = language.ifBlank { null }
                                if (screenId != null) {
                                    val existing = initialSnippet ?: snippetRepository.getSnippetSync(screenId)
                                    if (existing != null) {
                                        val updated =
                                            existing.copy(
                                                title = effectiveTitle,
                                                code = code,
                                                language = effectiveLanguage,
                                                tags = tags.map { Tag(name = it) },
                                            )
                                        snippetRepository.updateSnippet(updated)
                                    }
                                } else {
                                    val draft =
                                        SnippetDraft(
                                            code = code,
                                            title = effectiveTitle,
                                            language = effectiveLanguage,
                                            source = SnippetSource.AUTHORED,
                                        )
                                    snippetRepository.saveSnippet(
                                        draft = draft,
                                        tags = tags,
                                        isSaved = true,
                                    )
                                }
                                navigator.pop()
                            }
                        }
                    }

                    SnippetEditorEvent.AskAi -> {
                        if (code.isNotBlank()) {
                            navigator.goTo(
                                ChatScreen(
                                    initialCode = code,
                                    initialLanguage = language.ifBlank { null },
                                    initialTitle = title.trim().ifBlank { null },
                                ),
                            )
                        }
                    }

                    SnippetEditorEvent.NavigateBack -> {
                        if (isDirty) {
                            showDiscardDialog = true
                        } else {
                            navigator.pop()
                        }
                    }

                    SnippetEditorEvent.DismissDiscardDialog -> {
                        showDiscardDialog = false
                    }

                    SnippetEditorEvent.ConfirmDiscard -> {
                        showDiscardDialog = false
                        navigator.pop()
                    }
                }
            },
        )
    }
}

/**
 * Normalizes a collection of raw tag strings by splitting each by commas or whitespace,
 * stripping leading `#` characters, filtering out blank strings, and deduplicating
 * case-insensitively while preserving insertion order.
 */
internal fun normalizeTags(rawTags: Iterable<String>): List<String> =
    rawTags
        .flatMap { it.split(Regex("[,\\s]+")) }
        .map { it.trim().trimStart('#') }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }
