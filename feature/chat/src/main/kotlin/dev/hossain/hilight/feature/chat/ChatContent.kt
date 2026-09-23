package dev.hossain.hilight.feature.chat

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.TopicEmblem
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.export.SnippetExportBottomSheet
import dev.hossain.hilight.core.highlight.ui.StreamingMarkdown
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.snippetFingerprint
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
    BackHandler(enabled = state.messages.isNotEmpty() || state.isStreaming) {
        if (state.isStreaming) {
            state.eventSink(ChatEvent.StopStreaming)
        }
        state.eventSink(ChatEvent.ClearConversation)
    }

    val listState = rememberLazyListState()
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    var userScrolledUp by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    // Each assistant message is rendered as one item per segment (see buildChatItems), so the
    // last list index is derived from the flattened items, not from state.messages.size.
    // NOTE: A single assistant message produces multiple rows (prose + code blocks). Scrolling
    // to messages.size - 1 would only scroll to the start of the response instead of the bottom.
    val chatItems = remember(state.messages) { buildChatItems(state.messages) }
    val lastItemIndex = chatItems.lastIndex.coerceAtLeast(0)

    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems == 0) return@derivedStateOf true
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf true
            val lastVisibleItem = visibleItems.last()
            val isLastItem = lastVisibleItem.index >= totalItems - 1
            if (!isLastItem) return@derivedStateOf false

            val viewportBottom = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding
            val itemBottom = lastVisibleItem.offset + lastVisibleItem.size
            // True if the item's bottom edge is within or at the bottom edge of the viewport
            itemBottom <= viewportBottom + 48
        }
    }

    // Detach from follow mode immediately when user manually drags the list
    LaunchedEffect(isDragged) {
        if (isDragged) {
            userScrolledUp = true
        }
    }

    // Re-engage follow mode when user scrolls all the way to the bottom and releases
    LaunchedEffect(isAtBottom, isDragged) {
        if (isAtBottom && !isDragged) {
            userScrolledUp = false
        }
    }

    // When the user sends a message, re-engage follow mode immediately and scroll down
    val lastMessage = state.messages.lastOrNull()
    LaunchedEffect(state.messages.size) {
        if (lastMessage?.isUser == true) {
            userScrolledUp = false
            if (chatItems.isNotEmpty()) {
                listState.animateScrollToItem(lastItemIndex, scrollOffset = 100_000)
            }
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

    // Auto-scroll to bottom as new content streams in, unless user is reading history (detached mode)
    val lastItemLength = lastMessage?.rawText?.length ?: 0
    LaunchedEffect(state.messages.size, lastItemLength) {
        if (chatItems.isNotEmpty() && !userScrolledUp && !isDragged) {
            if (state.isStreaming) {
                // Instant scroll anchors the bottom edge without launching jittery animations on each token
                listState.scrollToItem(lastItemIndex, scrollOffset = 100_000)
            } else {
                listState.animateScrollToItem(lastItemIndex, scrollOffset = 100_000)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier =
                            Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable(
                                    onClickLabel = "Open AI Coding Tutor settings",
                                ) {
                                    state.eventSink(ChatEvent.OpenAiTutorSettings)
                                }.padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "AI Code Assistant",
                            style = MaterialTheme.typography.titleLarge,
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
                showDisclaimer = state.messages.isEmpty(),
                onInputChange = { state.eventSink(ChatEvent.UpdateInput(it)) },
                onSend = { state.eventSink(ChatEvent.SendMessage) },
                onStop = { state.eventSink(ChatEvent.StopStreaming) },
            )
        },
    ) { innerPadding ->
        val canvasGlowColor =
            state.selectedLanguage?.let {
                languageThemeColor(it, MaterialTheme.colorScheme)
            } ?: MaterialTheme.colorScheme.tertiary

        val layoutDirection = LocalLayoutDirection.current

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding(),
                    ).ambientRadialScrim(color = canvasGlowColor),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            end = innerPadding.calculateEndPadding(layoutDirection),
                        ),
            ) {
                if (state.errorMessage != null) {
                    ErrorBanner(
                        message = state.errorMessage,
                        onDismiss = { state.eventSink(ChatEvent.DismissError) },
                    )
                }

                if (state.messages.isEmpty()) {
                    EmptyStateView(
                        selectedLanguage = state.selectedLanguage,
                        onSuggestionClicked = { prompt, lang ->
                            state.eventSink(ChatEvent.SuggestionClicked(prompt, lang))
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = chatItems,
                            key = { it.key },
                        ) { item ->
                            when (item) {
                                is ChatListItem.UserBubble -> {
                                    UserMessageBubble(text = item.message.rawText)
                                }

                                is ChatListItem.Thinking -> {
                                    AssistantThinkingRow()
                                }

                                is ChatListItem.AssistantSegmentItem -> {
                                    AssistantSegment(
                                        segment = item.segment,
                                        appearanceSettings = state.appearanceSettings,
                                        isSnippetSaved = { code ->
                                            snippetFingerprint(code) in state.savedSnippetFingerprints
                                        },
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
                }
            }

            AnimatedVisibility(
                visible = userScrolledUp && state.messages.isNotEmpty() && !isAtBottom,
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
                            listState.animateScrollToItem(lastItemIndex, scrollOffset = 100_000)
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
                    Text(
                        text = if (state.isStreaming) "New messages below" else "Jump to bottom",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }

    exportSegment?.let { (code, lang) ->
        SnippetExportBottomSheet(
            code = code,
            language = lang ?: "kotlin",
            title = "AI Snippet",
            appearanceSettings = state.appearanceSettings,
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

/**
 * A single row rendered by the chat [LazyColumn].
 *
 * An assistant response is intentionally split into one item **per segment** (prose vs. code)
 * rather than rendered as a single item. A whole response can be far taller than the viewport,
 * and Compose stops delivering touch events to interactive children (the code-block
 * Save/Edit/Export buttons) buried deep inside an over-tall layout node — leaving them visible
 * but unresponsive. Keeping every code block in its own small item avoids that.
 */
private sealed interface ChatListItem {
    val key: String

    data class UserBubble(
        val message: ChatUiMessage,
    ) : ChatListItem {
        override val key: String get() = message.id
    }

    data class Thinking(
        val messageId: String,
    ) : ChatListItem {
        override val key: String get() = "$messageId-thinking"
    }

    data class AssistantSegmentItem(
        val messageId: String,
        val index: Int,
        val segment: ChatSegment,
    ) : ChatListItem {
        override val key: String get() = "$messageId-seg-$index"
    }
}

/** Flattens messages into per-segment list items (see [ChatListItem]). */
private fun buildChatItems(messages: List<ChatUiMessage>): List<ChatListItem> =
    buildList {
        messages.forEach { message ->
            when {
                message.isUser -> {
                    add(ChatListItem.UserBubble(message))
                }

                message.isStreaming && message.rawText.isEmpty() -> {
                    add(ChatListItem.Thinking(message.id))
                }

                // Fallback: when segments have not been parsed yet (e.g. before MarkdownStreamSegmenter
                // emits the first fence or in tests/previews), emit rawText as prose so text remains visible.
                message.segments.isEmpty() -> {
                    if (message.rawText.isNotBlank()) {
                        add(ChatListItem.AssistantSegmentItem(message.id, 0, ChatSegment.Prose(message.rawText)))
                    }
                }

                else -> {
                    message.segments.forEachIndexed { index, segment ->
                        add(ChatListItem.AssistantSegmentItem(message.id, index, segment))
                    }
                }
            }
        }
    }

@Composable
private fun UserMessageBubble(
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AssistantThinkingRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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

/**
 * Renders a single assistant [ChatSegment]. Prose is rendered as Markdown text; a code segment
 * reuses [StreamingMarkdown] (via a fenced block) so it keeps the existing syntax-highlighted
 * code block plus its Save/Edit/Export action row — now confined to a small, tappable item.
 */
@Composable
private fun AssistantSegment(
    segment: ChatSegment,
    isSnippetSaved: (String) -> Boolean,
    onSaveToNotebook: (String, String?) -> Unit,
    onOpenInEditor: (String) -> Unit,
    onExportImage: (String, String?) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
) {
    when (segment) {
        is ChatSegment.Prose -> {
            if (segment.text.isNotBlank()) {
                StreamingMarkdown(
                    content = segment.text,
                    modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    appearanceSettings = appearanceSettings,
                )
            }
        }

        is ChatSegment.Code -> {
            // Re-wrap code in fenced backticks so StreamingMarkdown's AST parses it into StreamingCodeBlock,
            // automatically wiring language badge chips, syntax theme selection, and the full action row
            // (Save to Notebook, Open in Editor, Export Image) without duplicating code block UI chrome.
            val fence = "```${segment.language.orEmpty()}\n${segment.code}\n```"
            StreamingMarkdown(
                content = fence,
                modifier = modifier.fillMaxWidth(),
                appearanceSettings = appearanceSettings,
                fallbackLanguage = segment.language,
                isSnippetSaved = isSnippetSaved,
                onSaveToNotebook = onSaveToNotebook,
                onOpenInEditor = onOpenInEditor,
                onExportImage = onExportImage,
                onShowSnackbar = onShowSnackbar,
            )
        }
    }
}

@Composable
private fun ChatInputBar(
    input: String,
    isStreaming: Boolean,
    showDisclaimer: Boolean,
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
        Column(
            modifier =
                Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            "Ask any programming question...",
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

            AnimatedVisibility(
                visible = showDisclaimer,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Row(
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.chat_info_24dp),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "AI can make mistakes. Verify responses.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateView(
    selectedLanguage: String?,
    onSuggestionClicked: (prompt: String, language: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggestions =
        remember(selectedLanguage) {
            if (selectedLanguage != null) {
                SUGGESTED_PROMPTS_BY_LANGUAGE[selectedLanguage.lowercase()]
                    ?: CURATED_GENERAL_PROMPTS
            } else {
                CURATED_GENERAL_PROMPTS
            }
        }

    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val cardGlowColor =
            selectedLanguage?.let {
                languageThemeColor(it, MaterialTheme.colorScheme)
            } ?: MaterialTheme.colorScheme.tertiary

        OutlinedCard(
            shape = RoundedCornerShape(20.dp),
            colors =
                CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .ambientRadialScrim(cardGlowColor)
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Ask a Programming Question",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text =
                        "Chat with AI to explore syntax, solve coding challenges, " +
                            "or generate code snippets you can save directly to your notebook. " +
                            "Always review and verify generated code before running.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.lightbulb_24dp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Suggested Questions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            suggestions.forEach { suggestion ->
                SuggestedQuestionCard(
                    suggestion = suggestion,
                    onClick = { onSuggestionClicked(suggestion.question, suggestion.language) },
                )
            }
        }
    }
}

@Composable
private fun SuggestedQuestionCard(
    suggestion: SuggestedPrompt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TopicEmblem(language = suggestion.language)
            Text(
                text = suggestion.question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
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
