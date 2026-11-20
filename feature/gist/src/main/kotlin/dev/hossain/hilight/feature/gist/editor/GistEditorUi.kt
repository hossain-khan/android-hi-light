package dev.hossain.hilight.feature.gist.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.catalog.LanguageCatalog
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.highlight.ui.CodeEditor
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.zacsweers.metro.AppScope
import dev.hossain.hilight.core.designsystem.R as DesignSystemR

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(GistEditorScreen::class, AppScope::class)
@Composable
fun GistEditorUi(
    state: GistEditorState,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(GistEditorEvent.DismissError)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (state.gistId != null) "Edit Gist" else "New Gist") },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(GistEditorEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { state.eventSink(GistEditorEvent.SaveClicked) },
                        enabled = !state.isSaving,
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                painter = painterResource(DesignSystemR.drawable.save_24dp),
                                contentDescription = "Save Gist",
                            )
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Description input
            OutlinedTextField(
                value = state.description,
                onValueChange = { state.eventSink(GistEditorEvent.UpdateDescription(it)) },
                label = { Text("Gist description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            // Visibility switch (only editable on creation, GitHub API restriction)
            if (state.gistId == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isPublic) "Public Gist" else "Secret Gist",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text =
                                    if (state.isPublic) {
                                        "Visible to anyone and searchable on GitHub"
                                    } else {
                                        "Only accessible via direct link"
                                    },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = state.isPublic,
                            onCheckedChange = { state.eventSink(GistEditorEvent.TogglePublic(it)) },
                        )
                    }
                }
            }

            // File management row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Files (${state.files.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(onClick = { state.eventSink(GistEditorEvent.AddFile) }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add File")
                }
            }

            // File selector tabs
            if (state.files.isNotEmpty()) {
                SecondaryScrollableTabRow(
                    selectedTabIndex = state.activeFileIndex.coerceIn(0, state.files.size - 1),
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    state.files.forEachIndexed { index, file ->
                        Tab(
                            selected = state.activeFileIndex == index,
                            onClick = { state.eventSink(GistEditorEvent.SelectFile(index)) },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = file.filename.ifBlank { "Untitled" },
                                        fontWeight = if (state.activeFileIndex == index) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    if (state.files.size > 1) {
                                        IconButton(
                                            onClick = { state.eventSink(GistEditorEvent.RemoveFile(index)) },
                                            modifier = Modifier.size(18.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove file",
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }
                }

                val activeFile = state.files.getOrNull(state.activeFileIndex)
                if (activeFile != null) {
                    OutlinedTextField(
                        value = activeFile.filename,
                        onValueChange = { state.eventSink(GistEditorEvent.UpdateFilename(state.activeFileIndex, it)) },
                        label = { Text("Filename (e.g. Solution.kt, script.py)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )

                    val fileExtension = activeFile.filename.substringAfterLast('.', "")
                    val detectedLanguage = LanguageCatalog.fromExtension(fileExtension) ?: "plaintext"

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Code Editor",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = detectedLanguage.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Surface(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 360.dp),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border =
                            BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            ),
                    ) {
                        key(state.activeFileIndex) {
                            var textFieldValue by rememberSaveable(state.activeFileIndex, stateSaver = TextFieldValue.Saver) {
                                mutableStateOf(
                                    TextFieldValue(
                                        text = activeFile.content,
                                        selection = TextRange(activeFile.content.length),
                                    ),
                                )
                            }

                            LaunchedEffect(activeFile.content) {
                                if (activeFile.content != textFieldValue.text) {
                                    val newSelection =
                                        if (textFieldValue.text.isEmpty()) {
                                            TextRange(activeFile.content.length)
                                        } else {
                                            TextRange(
                                                start = textFieldValue.selection.start.coerceAtMost(activeFile.content.length),
                                                end = textFieldValue.selection.end.coerceAtMost(activeFile.content.length),
                                            )
                                        }
                                    textFieldValue =
                                        textFieldValue.copy(
                                            text = activeFile.content,
                                            selection = newSelection,
                                        )
                                }
                            }

                            CodeEditor(
                                value = textFieldValue,
                                onValueChange = { newValue ->
                                    textFieldValue = newValue
                                    state.eventSink(GistEditorEvent.UpdateContent(state.activeFileIndex, newValue.text))
                                },
                                language = detectedLanguage,
                                appearanceSettings = state.appearanceSettings,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun GistEditorUiPreview() {
    HiLightTheme {
        HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
            GistEditorUi(
                state =
                    GistEditorState(
                        description = "Algorithm sample",
                        isPublic = false,
                        files =
                            listOf(
                                EditableGistFile("QuickSort.kt", "fun sort() {}"),
                                EditableGistFile("README.md", "# Documentation"),
                            ),
                    ),
            )
        }
    }
}
