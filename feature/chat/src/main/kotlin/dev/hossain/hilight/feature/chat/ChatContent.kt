package dev.hossain.hilight.feature.chat

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.export.SnippetExportBottomSheet
import dev.hossain.hilight.core.highlight.ui.StreamingCodeBlock
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.screens.ChatScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

private val SUPPORTED_LANGUAGES =
    listOf(
        "kotlin" to "Kotlin",
        "python" to "Python",
        "rust" to "Rust",
        "swift" to "Swift",
        "go" to "Go",
        "typescript" to "TypeScript",
        "json" to "JSON",
        "sql" to "SQL",
    )

@CircuitInject(ChatScreen::class, AppScope::class)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ChatContent(
    state: ChatState,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    var userScrolledUp by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems == 0) {
                true
            } else {
                val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                lastVisibleItem != null && lastVisibleItem.index >= totalItems - 1
            }
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom) {
            userScrolledUp = false
        }
    }

    LaunchedEffect(isDragged) {
        if (isDragged && !isAtBottom) {
            userScrolledUp = true
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var exportSegment by remember { mutableStateOf<Pair<String, String?>?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(ChatEvent.DismissSnackbar)
        }
    }

    // Auto-scroll to bottom as new content streams in, unless user is reading history
    val lastItemLength =
        state.messages
            .lastOrNull()
            ?.rawText
            ?.length ?: 0
    LaunchedEffect(state.messages.size, lastItemLength) {
        if (state.messages.isNotEmpty() && !userScrolledUp && !isDragged) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AI Coding Tutor",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.providerSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    LanguageSelectorChip(
                        currentLanguage = state.selectedLanguage,
                        onLanguageSelected = { state.eventSink(ChatEvent.SelectLanguage(it)) },
                    )
                    if (state.messages.isNotEmpty()) {
                        IconButton(
                            onClick = { state.eventSink(ChatEvent.ClearConversation) },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear Conversation",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
        bottomBar = {
            ChatInputBar(
                input = state.currentInput,
                isStreaming = state.isStreaming,
                onInputChange = { state.eventSink(ChatEvent.UpdateInput(it)) },
                onSend = { state.eventSink(ChatEvent.SendMessage) },
                onStop = { state.eventSink(ChatEvent.StopStreaming) },
            )
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                if (state.errorMessage != null) {
                    ErrorBanner(
                        message = state.errorMessage,
                        onDismiss = { state.eventSink(ChatEvent.DismissError) },
                    )
                }

                if (state.messages.isEmpty()) {
                    EmptyStateView(
                        onSuggestionClicked = { prompt, lang ->
                            state.eventSink(ChatEvent.SuggestionClicked(prompt, lang))
                        },
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(
                            items = state.messages,
                            key = { it.id },
                        ) { message ->
                            ChatMessageItem(
                                message = message,
                                onSaveToNotebook = { code, lang ->
                                    state.eventSink(ChatEvent.SaveToNotebook(code, lang))
                                },
                                onOpenInEditor = { state.eventSink(ChatEvent.OpenInEditor(it)) },
                                onExportImage = { code, lang ->
                                    exportSegment = code to lang
                                },
                                onShowSnackbar = { state.eventSink(ChatEvent.ShowSnackbar(it)) },
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = userScrolledUp && state.messages.isNotEmpty(),
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        coroutineScope.launch {
                            userScrolledUp = false
                            listState.animateScrollToItem(state.messages.size - 1)
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Jump to Bottom", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }

    exportSegment?.let { (code, lang) ->
        SnippetExportBottomSheet(
            code = code,
            language = lang ?: "kotlin",
            title = "AI Snippet",
            onDismissRequest = { exportSegment = null },
        )
    }
}

@Composable
private fun LanguageSelectorChip(
    currentLanguage: String?,
    onLanguageSelected: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val displayLabel = currentLanguage?.replaceFirstChar { it.uppercase() } ?: "Any"

    Box {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(displayLabel, style = MaterialTheme.typography.labelMedium) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Select language",
                    modifier = Modifier.size(16.dp),
                )
            },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("Auto / Any") },
                onClick = {
                    onLanguageSelected(null)
                    expanded = false
                },
            )
            SUPPORTED_LANGUAGES.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onLanguageSelected(id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChatMessageItem(
    message: ChatUiMessage,
    onSaveToNotebook: (String, String?) -> Unit,
    onOpenInEditor: (String) -> Unit,
    onExportImage: (String, String?) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.widthIn(max = 300.dp),
            ) {
                Text(
                    text = message.rawText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        } else {
            Card(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                border =
                    BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .ambientRadialScrim(
                            color = MaterialTheme.colorScheme.primary,
                            alpha = 0.04f,
                        ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (message.isStreaming && message.segments.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            CircularWavyProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    message.segments.forEach { segment ->
                        when (segment) {
                            is ChatSegment.Prose -> {
                                Text(
                                    text = segment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            is ChatSegment.Code -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    StreamingCodeBlock(
                                        code = segment.code.ifEmpty { "// ..." },
                                        language = segment.language ?: "text",
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                    ) {
                                        TextButton(
                                            onClick = {
                                                coroutineScope.launch {
                                                    clipboard.setClipEntry(
                                                        ClipEntry(ClipData.newPlainText("Code", segment.code)),
                                                    )
                                                }
                                                onShowSnackbar("Copied to clipboard")
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                "Copy",
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                        TextButton(
                                            onClick = { onSaveToNotebook(segment.code, segment.language) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Save",
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                        TextButton(
                                            onClick = { onOpenInEditor(segment.code) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Edit",
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                        TextButton(
                                            onClick = { onExportImage(segment.code, segment.language) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Export",
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    input: String,
    isStreaming: Boolean,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .imePadding(),
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier =
                Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        "Ask a coding question...",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
            )

            if (isStreaming) {
                FilledIconButton(
                    onClick = onStop,
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Stop Generation",
                    )
                }
            } else {
                FilledIconButton(
                    onClick = onSend,
                    enabled = input.isNotBlank(),
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Prompt",
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyStateView(
    onSuggestionClicked: (prompt: String, language: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OutlinedCard(
            shape = RoundedCornerShape(20.dp),
            colors =
                CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .ambientRadialScrim(MaterialTheme.colorScheme.primary, alpha = 0.08f),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Code with AI",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text =
                        "Your personal coding tutor. Ask syntax questions, " +
                            "request algorithmic implementations, or explore idiomatic patterns across languages.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Try asking:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SuggestionChipItem("Kotlin coroutines Dispatchers.IO vs Default", "kotlin", onSuggestionClicked)
                    SuggestionChipItem("TypeScript debounce function", "typescript", onSuggestionClicked)
                    SuggestionChipItem("Rust Result and ? operator", "rust", onSuggestionClicked)
                    SuggestionChipItem("Python async web fetcher", "python", onSuggestionClicked)
                    SuggestionChipItem("Compose State Hoisting pattern", "kotlin", onSuggestionClicked)
                }
            }
        }
    }
}

@Composable
private fun SuggestionChipItem(
    prompt: String,
    language: String,
    onSuggestionClicked: (prompt: String, language: String?) -> Unit,
) {
    AssistChip(
        onClick = { onSuggestionClicked(prompt, language) },
        label = {
            Text(
                prompt,
                style = MaterialTheme.typography.bodySmall,
            )
        },
    )
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun ChatContentEmptyPreview() {
    HiLightTheme {
        ChatContent(
            state =
                ChatState(
                    messages = emptyList(),
                    currentInput = "",
                    selectedLanguage = "kotlin",
                    isStreaming = false,
                    errorMessage = null,
                    snackbarMessage = null,
                    eventSink = {},
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun ChatContentConversationPreview() {
    HiLightTheme {
        ChatContent(
            state =
                ChatState(
                    messages =
                        listOf(
                            ChatUiMessage(
                                id = "1",
                                isUser = true,
                                rawText = "How do I write a Hello World in Kotlin?",
                                segments = listOf(ChatSegment.Prose("How do I write a Hello World in Kotlin?")),
                            ),
                            ChatUiMessage(
                                id = "2",
                                isUser = false,
                                rawText =
                                    "Here is a standard Kotlin program:\n```kotlin\nfun main() {\n" +
                                        "    println(\"Hello, World!\")\n}\n```\nYou can run it directly.",
                                segments =
                                    listOf(
                                        ChatSegment.Prose("Here is a standard Kotlin program:"),
                                        ChatSegment.Code(
                                            "kotlin",
                                            "fun main() {\n    println(\"Hello, World!\")\n}",
                                            isComplete = true,
                                        ),
                                        ChatSegment.Prose("You can run it directly."),
                                    ),
                            ),
                        ),
                    currentInput = "",
                    selectedLanguage = "kotlin",
                    isStreaming = false,
                    errorMessage = null,
                    snackbarMessage = null,
                    eventSink = {},
                ),
        )
    }
}
