package dev.hossain.hilight.feature.snippeteditor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.highlight.ui.LocalHighlightTheme
import dev.hossain.highlight.ui.rememberHighlightEngine
import dev.hossain.hilight.core.designsystem.component.LanguagePickerSheet
import dev.hossain.hilight.core.designsystem.component.PlaygroundOutputBottomSheet
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.languageDisplayName
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.catalog.LanguageCatalog
import dev.hossain.hilight.core.highlight.detection.LanguageDetector
import dev.hossain.hilight.core.highlight.ui.CodeEditor
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.delay

@CircuitInject(SnippetEditorScreen::class, AppScope::class)
@Composable
fun SnippetEditor(
    state: SnippetEditorState,
    modifier: Modifier = Modifier,
) {
    SnippetEditorContent(
        state = state,
        modifier = modifier,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun SnippetEditorContent(
    state: SnippetEditorState,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = true) {
        state.eventSink(SnippetEditorEvent.NavigateBack)
    }

    val isInspection = LocalInspectionMode.current
    var availableLanguages by remember { mutableStateOf(LanguageCatalog.allLanguages) }
    var detectedLanguageSuggestion by remember { mutableStateOf<String?>(null) }
    if (!isInspection) {
        val engine = rememberHighlightEngine()
        val highlightTheme = LocalHighlightTheme.current
        LaunchedEffect(engine) {
            val languages = LanguageCatalog.supportedLanguages(engine)
            if (languages.isNotEmpty()) {
                availableLanguages = languages
            }
        }

        // Clear suggestion immediately if the selected language matches
        LaunchedEffect(state.language) {
            if (detectedLanguageSuggestion.equals(state.language, ignoreCase = true)) {
                detectedLanguageSuggestion = null
            }
        }

        // Detect language when code is present and surface suggestion chip
        LaunchedEffect(state.code) {
            if (state.code.isBlank()) {
                detectedLanguageSuggestion = null
                return@LaunchedEffect
            }
            delay(400)
            val detection = LanguageDetector.detectLanguage(engine, state.code, highlightTheme)
            val detected = detection.language
            detectedLanguageSuggestion =
                detected?.takeIf { !it.equals(state.language, ignoreCase = true) }
        }
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val tagFocusRequester = remember { FocusRequester() }
    var isAddingTag by remember { mutableStateOf(false) }
    var newTagText by remember { mutableStateOf("") }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(SnippetEditorEvent.DismissSnackbar)
        }
    }

    LaunchedEffect(isAddingTag) {
        if (isAddingTag) {
            tagFocusRequester.requestFocus()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.id != null) "Edit Snippet" else "New Snippet",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(SnippetEditorEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                        )
                    }
                },
                actions = {
                    if (state.isPlaygroundSupported && state.code.isNotBlank()) {
                        IconButton(
                            onClick = { state.eventSink(SnippetEditorEvent.RunCode()) },
                            enabled = !state.isSaving,
                        ) {
                            Icon(
                                painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.play_arrow_24dp),
                                contentDescription = "Run code snippet",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (state.isSaving) {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(24.dp).padding(end = 8.dp),
                        )
                    } else {
                        TextButton(
                            onClick = { state.eventSink(SnippetEditorEvent.SaveSnippet) },
                        ) {
                            Icon(
                                painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.save_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save")
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
            )
        },
    ) { paddingValues ->
        val canvasGlowColor = languageThemeColor(state.language, MaterialTheme.colorScheme)
        val layoutDirection = LocalLayoutDirection.current
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = paddingValues.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding(),
                    ).ambientRadialScrim(color = canvasGlowColor),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = paddingValues.calculateStartPadding(layoutDirection),
                            end = paddingValues.calculateEndPadding(layoutDirection),
                        ).consumeWindowInsets(paddingValues)
                        .imePadding()
                        .padding(horizontal = 16.dp),
            ) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = { state.eventSink(SnippetEditorEvent.TitleChanged(it)) },
                    placeholder = { Text("Snippet title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = MaterialTheme.shapes.medium,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Metadata row: Language selector and Tag chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssistChip(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            state.eventSink(SnippetEditorEvent.OpenLanguagePicker)
                        },
                        label = {
                            Text(
                                text = state.language.ifBlank { "Select Language" },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select language",
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )

                    detectedLanguageSuggestion?.let { suggestedLang ->
                        SuggestionChip(
                            onClick = {
                                state.eventSink(SnippetEditorEvent.LanguageSelected(suggestedLang))
                                detectedLanguageSuggestion = null
                            },
                            label = {
                                Text(
                                    text = "Detected: ${languageDisplayName(suggestedLang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.code_24dp),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        )
                    }

                    if (!isAddingTag) {
                        AssistChip(
                            onClick = { isAddingTag = true },
                            label = { Text("Tag") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add tag",
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }
                }

                // Inline Tag Creator or Tag flow row
                if (isAddingTag) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newTagText,
                            onValueChange = { newTagText = it },
                            placeholder = {
                                Text(
                                    text = "Tags (comma or space)",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            singleLine = true,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .focusRequester(tagFocusRequester),
                            shape = MaterialTheme.shapes.small,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions =
                                KeyboardActions(
                                    onDone = {
                                        if (newTagText.isNotBlank()) {
                                            state.eventSink(SnippetEditorEvent.AddTag(newTagText.trim()))
                                            newTagText = ""
                                        }
                                        isAddingTag = false
                                    },
                                ),
                        )
                        IconButton(
                            onClick = {
                                if (newTagText.isNotBlank()) {
                                    state.eventSink(SnippetEditorEvent.AddTag(newTagText.trim()))
                                    newTagText = ""
                                }
                                isAddingTag = false
                            },
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Confirm tag")
                        }
                        IconButton(
                            onClick = {
                                newTagText = ""
                                isAddingTag = false
                            },
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel tag")
                        }
                    }
                }

                if (state.tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        state.tags.forEach { tag ->
                            InputChip(
                                selected = false,
                                onClick = { state.eventSink(SnippetEditorEvent.RemoveTag(tag)) },
                                label = { Text("#${tag.trimStart('#')}") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove tag $tag",
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Recessed Code Editor container
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(bottom = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border =
                        BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        ),
                ) {
                    var textFieldValue by rememberSaveable(state.id, stateSaver = TextFieldValue.Saver) {
                        mutableStateOf(
                            TextFieldValue(
                                text = state.code,
                                selection = TextRange(state.code.length),
                            ),
                        )
                    }

                    // Synchronize textFieldValue when external state updates code (e.g. async load from database),
                    // while preserving the user's cursor position during active typing.
                    LaunchedEffect(state.code) {
                        if (state.code != textFieldValue.text) {
                            val newSelection =
                                if (textFieldValue.text.isEmpty()) {
                                    TextRange(state.code.length)
                                } else {
                                    TextRange(
                                        start = textFieldValue.selection.start.coerceAtMost(state.code.length),
                                        end = textFieldValue.selection.end.coerceAtMost(state.code.length),
                                    )
                                }
                            textFieldValue =
                                textFieldValue.copy(
                                    text = state.code,
                                    selection = newSelection,
                                )
                        }
                    }

                    val horizontalScrollState = rememberScrollState()

                    CodeEditor(
                        value = textFieldValue,
                        onValueChange = { newValue ->
                            textFieldValue = newValue
                            state.eventSink(SnippetEditorEvent.CodeChanged(newValue.text))
                        },
                        language = state.language.ifBlank { "plaintext" },
                        appearanceSettings = state.appearanceSettings,
                        horizontalScrollState = horizontalScrollState,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    if (state.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { state.eventSink(SnippetEditorEvent.DismissDiscardDialog) },
            title = { Text("Discard changes?") },
            text = { Text("You have unsaved changes. Are you sure you want to discard them?") },
            confirmButton = {
                TextButton(
                    onClick = { state.eventSink(SnippetEditorEvent.ConfirmDiscard) },
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { state.eventSink(SnippetEditorEvent.DismissDiscardDialog) },
                ) {
                    Text("Keep editing")
                }
            },
        )
    }

    if (state.showLanguagePicker) {
        LanguagePickerSheet(
            languages = availableLanguages,
            selectedLanguage = state.language,
            onLanguageSelected = { state.eventSink(SnippetEditorEvent.LanguageSelected(it)) },
            onDismiss = { state.eventSink(SnippetEditorEvent.DismissLanguagePicker) },
        )
    }

    if (state.showOutputSheet) {
        PlaygroundOutputBottomSheet(
            language = state.language,
            result = state.executionResult,
            isLoading = state.isExecutingCode,
            onRerun = { bypassCache ->
                state.eventSink(SnippetEditorEvent.RunCode(bypassCache = bypassCache))
            },
            onDismiss = { state.eventSink(SnippetEditorEvent.DismissOutputSheet) },
        )
    }
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@ThemePreviews
@Composable
private fun SnippetEditorEmptyPreview() {
    HiLightTheme {
        SnippetEditorContent(
            state =
                SnippetEditorState(
                    title = "",
                    code = "",
                    language = "kotlin",
                    tags = emptyList(),
                    isDirty = false,
                    eventSink = {},
                ),
        )
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun SnippetEditorPopulatedPreview() {
    HiLightTheme {
        SnippetEditorContent(
            state =
                SnippetEditorState(
                    id = 1L,
                    title = "Binary Search in Kotlin",
                    code = "fun binarySearch(arr: IntArray, target: Int): Int {\n    return -1\n}",
                    language = "kotlin",
                    tags = listOf("algorithm", "search"),
                    isDirty = true,
                    eventSink = {},
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun SnippetEditorDiscardDialogPreview() {
    HiLightTheme {
        SnippetEditorContent(
            state =
                SnippetEditorState(
                    title = "Unsaved draft",
                    code = "val foo = 1",
                    language = "kotlin",
                    showDiscardDialog = true,
                    eventSink = {},
                ),
        )
    }
}
