package dev.hossain.hilight.feature.chat

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.HiLightComposeDefaults
import dev.hossain.hilight.core.designsystem.component.PlaygroundOutputBottomSheet
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.export.SnippetExportBottomSheet
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatThreadSummary
import dev.hossain.hilight.core.model.PlaygroundLanguage
import dev.hossain.hilight.core.model.snippetFingerprint
import dev.hossain.hilight.core.screens.ChatScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch
import dev.hossain.hilight.core.designsystem.R as DesignR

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
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3AdaptiveApi::class,
)
@Composable
fun ChatContent(
    state: ChatState,
    modifier: Modifier = Modifier,
) {
    // Non-destructive back handling: stop active generation (preserving partial text) instead of wiping history.
    BackHandler(enabled = state.isStreaming) {
        state.eventSink(ChatEvent.StopStreaming)
    }

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isExpanded = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    var renameTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val context = LocalContext.current
    LaunchedEffect(state.shareMarkdownPayload) {
        val payload = state.shareMarkdownPayload ?: return@LaunchedEffect
        val (title, markdown) = payload
        val sendIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, markdown)
            }
        context.startActivity(Intent.createChooser(sendIntent, "Share conversation"))
        state.eventSink(ChatEvent.DismissShareMarkdown)
    }

    val onRequestRenameSummary: (ChatThreadSummary) -> Unit = { summary ->
        renameTarget = summary.thread.id to summary.thread.title
    }
    val onRequestDeleteSummary: (ChatThreadSummary) -> Unit = { summary ->
        deleteTarget = summary.thread.id to summary.thread.title
    }

    if (isExpanded) {
        Row(modifier = modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.width(320.dp).fillMaxHeight(),
            ) {
                ThreadHistoryContent(
                    threads = state.threads,
                    activeThreadId = state.activeThreadId,
                    searchQuery = state.threadSearchQuery,
                    onSearchQueryChange = { state.eventSink(ChatEvent.UpdateThreadSearchQuery(it)) },
                    onNewChat = { state.eventSink(ChatEvent.StartNewChat) },
                    onSelectThread = { state.eventSink(ChatEvent.SelectThread(it)) },
                    onTogglePin = { summary ->
                        state.eventSink(ChatEvent.TogglePinThread(summary.thread.id, !summary.thread.isPinned))
                    },
                    onRequestRename = onRequestRenameSummary,
                    onRequestDelete = onRequestDeleteSummary,
                    modifier = Modifier.fillMaxSize().statusBarsPadding().padding(top = 12.dp),
                )
            }
            VerticalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )
            ChatMainPane(
                state = state,
                showHistoryButton = false,
                onRequestRenameActive = {
                    val id = state.activeThreadId ?: return@ChatMainPane
                    renameTarget = id to (state.activeThreadTitle ?: "Conversation")
                },
                onRequestDeleteActive = {
                    val id = state.activeThreadId ?: return@ChatMainPane
                    deleteTarget = id to (state.activeThreadTitle ?: "Conversation")
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    } else {
        ChatMainPane(
            state = state,
            showHistoryButton = true,
            onRequestRenameActive = {
                val id = state.activeThreadId ?: return@ChatMainPane
                renameTarget = id to (state.activeThreadTitle ?: "Conversation")
            },
            onRequestDeleteActive = {
                val id = state.activeThreadId ?: return@ChatMainPane
                deleteTarget = id to (state.activeThreadTitle ?: "Conversation")
            },
            modifier = modifier.fillMaxSize(),
        )

        if (state.isHistorySheetVisible) {
            ThreadHistoryBottomSheet(
                threads = state.threads,
                activeThreadId = state.activeThreadId,
                searchQuery = state.threadSearchQuery,
                onSearchQueryChange = { state.eventSink(ChatEvent.UpdateThreadSearchQuery(it)) },
                onNewChat = { state.eventSink(ChatEvent.StartNewChat) },
                onSelectThread = { state.eventSink(ChatEvent.SelectThread(it)) },
                onTogglePin = { summary ->
                    state.eventSink(ChatEvent.TogglePinThread(summary.thread.id, !summary.thread.isPinned))
                },
                onRequestRename = onRequestRenameSummary,
                onRequestDelete = onRequestDeleteSummary,
                onDismissRequest = { state.eventSink(ChatEvent.CloseHistorySheet) },
            )
        }
    }

    renameTarget?.let { (threadId, currentTitle) ->
        RenameThreadDialog(
            initialTitle = currentTitle,
            onConfirm = { newTitle ->
                state.eventSink(ChatEvent.RenameThread(threadId, newTitle))
                renameTarget = null
            },
            onDismiss = { renameTarget = null },
        )
    }

    deleteTarget?.let { (threadId, title) ->
        DeleteThreadDialog(
            threadTitle = title,
            onConfirm = {
                state.eventSink(ChatEvent.DeleteThread(threadId))
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }

    state.runnabilityPromptTarget?.let { target ->
        RunnabilityWarningDialog(
            target = target,
            onMakeRunnableWithAi = {
                state.eventSink(ChatEvent.AskAiToMakeRunnable(target.code, target.language))
            },
            onOpenInEditor = {
                state.eventSink(ChatEvent.OpenInEditor(target.code))
            },
            onRunAnyway = {
                state.eventSink(ChatEvent.RunCodeBlockAnyway(target.code, target.language))
            },
            onDismiss = {
                state.eventSink(ChatEvent.DismissRunnabilityDialog)
            },
        )
    }

    state.activePlaygroundExecution?.let { execution ->
        PlaygroundOutputBottomSheet(
            language = execution.language,
            result = execution.result,
            isLoading = execution.isExecuting,
            onRerun = { bypassCache -> state.eventSink(ChatEvent.RerunPlayground(bypassCache)) },
            onDismiss = { state.eventSink(ChatEvent.DismissPlaygroundSheet) },
            attributionNotice = execution.attributionNotice,
            upstreamUrl = execution.upstreamUrl,
            onOpenInEditor = { state.eventSink(ChatEvent.OpenInEditor(execution.code)) },
            onFixWithAi = { diagnostic ->
                state.eventSink(
                    ChatEvent.AskAiToFixError(
                        code = execution.code,
                        language = execution.language,
                        diagnostic = diagnostic,
                    ),
                )
            },
        )
    }
}

@Composable
private fun RunnabilityWarningDialog(
    target: RunnabilityPromptTarget,
    onMakeRunnableWithAi: () -> Unit,
    onOpenInEditor: () -> Unit,
    onRunAnyway: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(target.result.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(target.result.message)
                TextButton(
                    onClick = onOpenInEditor,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                ) {
                    Text("Open in Editor")
                }
                TextButton(
                    onClick = onRunAnyway,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                ) {
                    Text("Run anyway")
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onMakeRunnableWithAi) {
                Text("Make runnable with AI")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChatMainPane(
    state: ChatState,
    showHistoryButton: Boolean,
    onRequestRenameActive: () -> Unit,
    onRequestDeleteActive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    var userScrolledUp by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    // Each assistant message is rendered as one item per segment (see buildChatItems), so the
    // last list index is derived from the flattened items, not from state.messages.size.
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
            itemBottom <= viewportBottom + 48
        }
    }

    // Reset scroll follow state when switching threads
    LaunchedEffect(state.activeThreadId) {
        userScrolledUp = false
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
    var threadMenuExpanded by remember { mutableStateOf(false) }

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
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    navigationIcon = {
                        if (state.canNavigateBack) {
                            IconButton(
                                onClick = { state.eventSink(ChatEvent.NavigateBack) },
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Navigate back",
                                )
                            }
                        } else if (showHistoryButton) {
                            IconButton(
                                onClick = { state.eventSink(ChatEvent.OpenHistorySheet) },
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.history_24dp),
                                    contentDescription = "Conversation History",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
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
                                text = state.activeThreadTitle ?: "AI Code Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = state.providerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    actions = {
                        if (state.canNavigateBack && showHistoryButton) {
                            IconButton(
                                onClick = { state.eventSink(ChatEvent.OpenHistorySheet) },
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.history_24dp),
                                    contentDescription = "Conversation History",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (state.activeThreadId != null || state.messages.isNotEmpty()) {
                            IconButton(
                                onClick = { state.eventSink(ChatEvent.StartNewChat) },
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.chat_add_24dp),
                                    contentDescription = "New Chat",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            LanguageSelectorChip(
                                currentLanguage = state.selectedLanguage,
                                onLanguageSelected = { state.eventSink(ChatEvent.SelectLanguage(it)) },
                            )
                        }
                        if (state.activeThreadId != null) {
                            Box {
                                IconButton(onClick = { threadMenuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Thread Options",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                DropdownMenu(
                                    expanded = threadMenuExpanded,
                                    onDismissRequest = { threadMenuExpanded = false },
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (state.isActiveThreadPinned) "Unpin" else "Pin")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                painter =
                                                    painterResource(
                                                        if (state.isActiveThreadPinned) {
                                                            DesignR.drawable.bookmark_24dp
                                                        } else {
                                                            DesignR.drawable.bookmark_border_24dp
                                                        },
                                                    ),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        onClick = {
                                            threadMenuExpanded = false
                                            state.eventSink(
                                                ChatEvent.TogglePinThread(
                                                    threadId = state.activeThreadId,
                                                    isPinned = !state.isActiveThreadPinned,
                                                ),
                                            )
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share as Markdown") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        onClick = {
                                            threadMenuExpanded = false
                                            state.eventSink(ChatEvent.ShareActiveThread)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Rename") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        onClick = {
                                            threadMenuExpanded = false
                                            onRequestRenameActive()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        onClick = {
                                            threadMenuExpanded = false
                                            onRequestDeleteActive()
                                        },
                                    )
                                }
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                )
            }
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
                        appearanceSettings = state.appearanceSettings,
                        attachedContext = state.attachedContext,
                        onDismissContext = { state.eventSink(ChatEvent.DismissAttachedContext) },
                        onQuickActionClicked = { label, prompt ->
                            state.eventSink(ChatEvent.QuickActionClicked(label, prompt))
                        },
                        onSuggestionClicked = { prompt, lang ->
                            state.eventSink(ChatEvent.SuggestionClicked(prompt, lang))
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        cacheWindow = HiLightComposeDefaults.DefaultListCacheWindow,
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
                                        isStreaming = state.isStreaming && item.messageId == lastMessage?.id,
                                        isSnippetSaved = { code ->
                                            snippetFingerprint(code) in state.savedSnippetFingerprints
                                        },
                                        onSaveToNotebook = { code, lang ->
                                            state.eventSink(ChatEvent.SaveToNotebook(code, lang))
                                        },
                                        onOpenInEditor = { code, _ ->
                                            state.eventSink(ChatEvent.OpenInEditor(code))
                                        },
                                        canRunLanguage = { lang ->
                                            state.isPlaygroundEnabled &&
                                                (
                                                    PlaygroundLanguage.isSupported(lang) ||
                                                        state.playgroundAttributions.findForLanguage(lang) != null
                                                )
                                        },
                                        onRunCode = { code, lang ->
                                            state.eventSink(ChatEvent.RunCodeBlock(code, lang))
                                        },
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
            title = state.activeThreadTitle ?: "AI Snippet",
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
                    activeThreadId = "thread-1",
                    activeThreadTitle = "Kotlin Hello World",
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
