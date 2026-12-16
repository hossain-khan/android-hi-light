package dev.hossain.hilight.feature.chat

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
import dev.hossain.hilight.core.data.ChatRepository
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetMetadataEnricher
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.DEFAULT_CHAT_THREAD_TITLE
import dev.hossain.hilight.core.model.MarkdownStreamSegmenter
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundLanguage
import dev.hossain.hilight.core.model.PlaygroundRunnabilityChecker
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.RunnabilityStatus
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.deriveThreadTitle
import dev.hossain.hilight.core.model.formatThreadAsMarkdown
import dev.hossain.hilight.core.model.snippetFingerprint
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.UUID

private const val MAX_CONTEXT_CODE_CHARS = 12_000

@CircuitInject(ChatScreen::class, AppScope::class)
@Composable
fun ChatPresenter(
    screen: ChatScreen,
    navigator: Navigator,
    chatRepository: ChatRepository,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
    playgroundRepository: PlaygroundRepository,
    snippetMetadataEnricher: SnippetMetadataEnricher,
): ChatState {
    val coroutineScope = rememberCoroutineScope()
    val chatSettings by chatRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
    val playgroundSettings by playgroundRepository.playgroundSettings.collectAsState(
        initial = PlaygroundSettings.Default,
    )
    val savedSnippets by snippetRepository.saved.collectAsState(initial = emptyList())
    val savedSnippetFingerprints =
        remember(savedSnippets) {
            savedSnippets.map { snippetFingerprint(it.code) }.toSet()
        }

    val providerSubtitle =
        when (chatSettings.provider) {
            ChatProvider.CLOUDFLARE_DEMO -> {
                "Gemma on Cloudflare AI"
            }

            ChatProvider.OPENROUTER_BYOK -> {
                val model = chatSettings.customModel.ifBlank { ChatSettings.DEFAULT_OPENROUTER_MODEL }
                "OpenRouter • $model"
            }

            ChatProvider.OPENCODE_BYOK -> {
                val model = chatSettings.customModel.ifBlank { ChatSettings.DEFAULT_OPENCODE_MODEL }
                "OpenCode • $model"
            }

            ChatProvider.CUSTOM -> {
                val model = chatSettings.customModel.ifBlank { "default" }
                "Custom • $model"
            }
        }

    // Launches on a fresh New Chat (null) while surviving rotation via rememberSaveable.
    var activeThreadId by rememberSaveable { mutableStateOf<String?>(null) }
    var currentInput by rememberSaveable { mutableStateOf("") }
    var selectedLanguage by rememberSaveable(screen) { mutableStateOf(screen.initialLanguage) }
    var contextDismissed by rememberSaveable(screen) { mutableStateOf(false) }
    var threadSearchQuery by rememberSaveable { mutableStateOf("") }
    var isHistorySheetVisible by rememberSaveable { mutableStateOf(false) }

    var isStreaming by remember { mutableStateOf(false) }
    var streamingMessage by remember { mutableStateOf<ChatUiMessage?>(null) }
    var streamingThreadId by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var shareMarkdownPayload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeJob by remember { mutableStateOf<Job?>(null) }
    var playgroundAttributions by remember { mutableStateOf(PlaygroundAttributions.DEFAULT_ATTRIBUTIONS) }
    var runnabilityPromptTarget by remember { mutableStateOf<RunnabilityPromptTarget?>(null) }
    var activePlaygroundExecution by remember { mutableStateOf<ChatPlaygroundExecution?>(null) }

    LaunchedEffect(playgroundSettings.isEnabled) {
        if (playgroundSettings.isEnabled) {
            val fetched = playgroundRepository.getAttributions()
            if (fetched != playgroundAttributions) {
                playgroundAttributions = fetched
            }
        }
    }

    val threadsFlow =
        remember(threadSearchQuery) {
            if (threadSearchQuery.isBlank()) {
                chatRepository.observeThreads()
            } else {
                chatRepository.searchThreads(threadSearchQuery)
            }
        }
    val threads by threadsFlow.collectAsState(initial = emptyList())

    val activeThreadFlow =
        remember(activeThreadId) {
            activeThreadId?.let { chatRepository.observeThread(it) } ?: flowOf(null)
        }
    val activeThread by activeThreadFlow.collectAsState(initial = null)

    val persistedMessagesFlow =
        remember(activeThreadId) {
            activeThreadId?.let { chatRepository.observeMessages(it) } ?: flowOf(emptyList())
        }
    val persistedMessages by persistedMessagesFlow.collectAsState(initial = emptyList())

    // Sync language selector when switching into a persisted thread.
    LaunchedEffect(activeThread?.id) {
        activeThread?.let { thread ->
            selectedLanguage = thread.language
        }
    }

    val attachedContext =
        remember(screen, contextDismissed, activeThreadId, persistedMessages.size) {
            val rawCode = screen.initialCode
            if (contextDismissed || rawCode.isNullOrBlank() || activeThreadId != null || persistedMessages.isNotEmpty()) {
                null
            } else {
                val isTruncated = rawCode.length > MAX_CONTEXT_CODE_CHARS
                val boundedCode = if (isTruncated) rawCode.take(MAX_CONTEXT_CODE_CHARS) else rawCode
                AttachedCodeContext(
                    title = screen.initialTitle?.takeIf { it.isNotBlank() },
                    code = boundedCode,
                    language = screen.initialLanguage?.takeIf { it.isNotBlank() },
                    lineCount = rawCode.lines().size,
                    isTruncated = isTruncated,
                )
            }
        }

    // Memoize Markdown segmentation for persisted messages so streaming tokens do not re-parse history.
    val persistedUiMessages =
        remember(persistedMessages) {
            persistedMessages.map { msg ->
                ChatUiMessage(
                    id = msg.id,
                    isUser = msg.role == ChatRole.USER,
                    rawText = msg.content,
                    segments =
                        if (msg.role == ChatRole.USER) {
                            listOf(ChatSegment.Prose(msg.content))
                        } else {
                            MarkdownStreamSegmenter.parse(msg.content)
                        },
                    isStreaming = false,
                )
            }
        }

    // Overlay the in-flight streaming message onto persisted Room messages without duplicating it on commit.
    val combinedMessages =
        remember(persistedUiMessages, streamingMessage, streamingThreadId, activeThreadId) {
            val activeStream = streamingMessage
            if (activeStream != null &&
                streamingThreadId == activeThreadId &&
                persistedUiMessages.none { it.id == activeStream.id }
            ) {
                persistedUiMessages + activeStream
            } else {
                persistedUiMessages
            }
        }

    fun stopActiveStreamAndPersistPartial() {
        val job = activeJob
        val partial = streamingMessage
        val threadId = streamingThreadId
        activeJob = null
        job?.cancel()
        isStreaming = false
        streamingMessage = null
        streamingThreadId = null

        if (partial != null && partial.rawText.isNotBlank() && threadId != null) {
            coroutineScope.launch {
                chatRepository.saveMessage(
                    threadId = threadId,
                    message =
                        ChatMessage(
                            id = partial.id,
                            role = ChatRole.ASSISTANT,
                            content = partial.rawText,
                        ),
                )
            }
        }
    }

    fun startStreamingPrompt(
        prompt: String,
        languageOverride: String? = null,
        threadTitleOverride: String? = null,
    ) {
        val trimmedPrompt = prompt.trim()
        if (trimmedPrompt.isEmpty() || isStreaming) return

        val ctx = attachedContext
        val effectivePrompt =
            if (ctx != null) {
                val langFence = ctx.language.orEmpty()
                val header = ctx.title?.let { "Context (`$it`):" } ?: "Context:"
                "$trimmedPrompt\n\n$header\n```$langFence\n${ctx.code}\n```"
            } else {
                trimmedPrompt
            }

        val derivedTitle =
            threadTitleOverride
                ?: ctx?.title?.let { deriveThreadTitle("$trimmedPrompt: $it") }
                ?: deriveThreadTitle(trimmedPrompt)

        if (ctx != null) {
            contextDismissed = true
        }

        val lang = languageOverride ?: selectedLanguage
        val priorHistory = persistedMessages.filter { it.content.isNotBlank() }
        val userMessage =
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.USER,
                content = effectivePrompt,
            )
        val assistantId = UUID.randomUUID().toString()

        currentInput = ""
        errorMessage = null
        isStreaming = true

        activeJob =
            coroutineScope.launch {
                val threadId =
                    activeThreadId
                        ?: chatRepository
                            .createThread(
                                title = derivedTitle,
                                language = lang,
                            ).id
                            .also { activeThreadId = it }

                chatRepository.saveMessage(threadId = threadId, message = userMessage)

                streamingThreadId = threadId
                streamingMessage =
                    ChatUiMessage(
                        id = assistantId,
                        isUser = false,
                        rawText = "",
                        segments = emptyList(),
                        isStreaming = true,
                    )

                var latestText = ""
                var hadError = false

                chatRepository
                    .sendPrompt(
                        prompt = effectivePrompt,
                        language = lang,
                        conversationHistory = priorHistory,
                        sessionId = threadId,
                    ).catch { throwable ->
                        hadError = true
                        errorMessage = throwable.message ?: "Failed to connect to AI assistant"
                    }.collect { accumulatedText ->
                        latestText = accumulatedText
                        val segments = MarkdownStreamSegmenter.parse(accumulatedText)
                        streamingMessage =
                            ChatUiMessage(
                                id = assistantId,
                                isUser = false,
                                rawText = accumulatedText,
                                segments = segments,
                                isStreaming = true,
                            )
                    }

                if (latestText.isNotBlank()) {
                    chatRepository.saveMessage(
                        threadId = threadId,
                        message =
                            ChatMessage(
                                id = assistantId,
                                role = ChatRole.ASSISTANT,
                                content = latestText,
                            ),
                    )
                }

                streamingMessage = null
                streamingThreadId = null
                isStreaming = false
                if (!hadError) {
                    errorMessage = null
                }
            }
    }

    return ChatState(
        activeThreadId = activeThreadId,
        activeThreadTitle = activeThread?.title,
        isActiveThreadPinned = activeThread?.isPinned == true,
        canNavigateBack = !screen.initialCode.isNullOrBlank(),
        attachedContext = attachedContext,
        threads = threads,
        threadSearchQuery = threadSearchQuery,
        isHistorySheetVisible = isHistorySheetVisible,
        shareMarkdownPayload = shareMarkdownPayload,
        messages = combinedMessages,
        currentInput = currentInput,
        selectedLanguage = selectedLanguage,
        isStreaming = isStreaming,
        errorMessage = errorMessage,
        snackbarMessage = snackbarMessage,
        providerSubtitle = providerSubtitle,
        savedSnippetFingerprints = savedSnippetFingerprints,
        appearanceSettings = appearanceSettings,
        isPlaygroundEnabled = playgroundSettings.isEnabled,
        playgroundAttributions = playgroundAttributions,
        runnabilityPromptTarget = runnabilityPromptTarget,
        activePlaygroundExecution = activePlaygroundExecution,
    ) { event ->
        when (event) {
            is ChatEvent.UpdateInput -> {
                currentInput = event.input
            }

            is ChatEvent.SelectLanguage -> {
                selectedLanguage = event.language
                val threadId = activeThreadId
                if (threadId != null) {
                    coroutineScope.launch {
                        chatRepository.updateThreadLanguage(threadId, event.language)
                    }
                }
            }

            ChatEvent.SendMessage -> {
                startStreamingPrompt(currentInput)
            }

            ChatEvent.StopStreaming -> {
                stopActiveStreamAndPersistPartial()
            }

            ChatEvent.StartNewChat -> {
                stopActiveStreamAndPersistPartial()
                activeThreadId = null
                contextDismissed = true
                errorMessage = null
                isHistorySheetVisible = false
            }

            ChatEvent.NavigateBack -> {
                stopActiveStreamAndPersistPartial()
                navigator.pop()
            }

            ChatEvent.DismissAttachedContext -> {
                contextDismissed = true
            }

            is ChatEvent.QuickActionClicked -> {
                val ctx = attachedContext
                val titleOverride =
                    ctx?.title?.let { deriveThreadTitle("${event.actionLabel}: $it") }
                        ?: deriveThreadTitle(event.actionLabel)
                startStreamingPrompt(
                    prompt = event.prompt,
                    threadTitleOverride = titleOverride,
                )
            }

            is ChatEvent.SelectThread -> {
                if (event.threadId != activeThreadId) {
                    stopActiveStreamAndPersistPartial()
                    activeThreadId = event.threadId
                    contextDismissed = true
                    errorMessage = null
                }
                isHistorySheetVisible = false
            }

            is ChatEvent.RenameThread -> {
                coroutineScope.launch {
                    chatRepository.renameThread(event.threadId, event.newTitle)
                    snackbarMessage = "Conversation renamed"
                }
            }

            is ChatEvent.TogglePinThread -> {
                coroutineScope.launch {
                    chatRepository.setThreadPinned(event.threadId, event.isPinned)
                    snackbarMessage = if (event.isPinned) "Conversation pinned" else "Conversation unpinned"
                }
            }

            is ChatEvent.DeleteThread -> {
                if (event.threadId == activeThreadId) {
                    activeJob?.cancel()
                    activeJob = null
                    isStreaming = false
                    streamingMessage = null
                    streamingThreadId = null
                    activeThreadId = null
                    errorMessage = null
                }
                coroutineScope.launch {
                    chatRepository.deleteThread(event.threadId)
                    snackbarMessage = "Conversation deleted"
                }
            }

            is ChatEvent.UpdateThreadSearchQuery -> {
                threadSearchQuery = event.query
            }

            ChatEvent.OpenHistorySheet -> {
                isHistorySheetVisible = true
            }

            ChatEvent.CloseHistorySheet -> {
                isHistorySheetVisible = false
            }

            ChatEvent.ShareActiveThread -> {
                val msgs = persistedMessages
                if (msgs.isNotEmpty()) {
                    val title = activeThread?.title ?: DEFAULT_CHAT_THREAD_TITLE
                    val lang = activeThread?.language ?: selectedLanguage
                    val markdown = formatThreadAsMarkdown(title = title, language = lang, messages = msgs)
                    shareMarkdownPayload = title to markdown
                }
            }

            ChatEvent.DismissShareMarkdown -> {
                shareMarkdownPayload = null
            }

            ChatEvent.ClearUnpinnedHistory -> {
                if (activeThread?.isPinned != true) {
                    activeJob?.cancel()
                    activeJob = null
                    isStreaming = false
                    streamingMessage = null
                    streamingThreadId = null
                    activeThreadId = null
                    errorMessage = null
                }
                coroutineScope.launch {
                    chatRepository.deleteUnpinnedThreads()
                    snackbarMessage = "Unpinned conversations cleared"
                }
            }

            ChatEvent.ClearAllHistory -> {
                activeJob?.cancel()
                activeJob = null
                isStreaming = false
                streamingMessage = null
                streamingThreadId = null
                activeThreadId = null
                errorMessage = null
                coroutineScope.launch {
                    chatRepository.deleteAllThreads()
                    snackbarMessage = "All conversations cleared"
                }
            }

            ChatEvent.DismissError -> {
                errorMessage = null
            }

            ChatEvent.DismissSnackbar -> {
                snackbarMessage = null
            }

            is ChatEvent.ShowSnackbar -> {
                snackbarMessage = event.message
            }

            is ChatEvent.SuggestionClicked -> {
                if (event.language != null) {
                    selectedLanguage = event.language
                }
                startStreamingPrompt(event.prompt, event.language)
            }

            is ChatEvent.SaveToNotebook -> {
                coroutineScope.launch {
                    val fingerprint = snippetFingerprint(event.code)
                    val existing =
                        savedSnippets.firstOrNull { snippetFingerprint(it.code) == fingerprint }
                            ?: snippetRepository.findSavedSnippetByCode(event.code)

                    if (existing != null) {
                        snippetRepository.deleteSnippet(existing.id)
                        snackbarMessage = "Removed from Notebook"
                    } else {
                        val langName = event.language ?: selectedLanguage ?: "kotlin"
                        val lines = event.code.lines().filter { it.isNotBlank() }
                        val title = lines.firstOrNull()?.trim()?.take(40) ?: "$langName Snippet"
                        val snippetId =
                            snippetRepository.saveSnippet(
                                draft =
                                    SnippetDraft(
                                        code = event.code,
                                        title = title,
                                        language = langName,
                                        source = SnippetSource.CHAT,
                                    ),
                                tags = listOf("ai-chat", langName),
                                isSaved = true,
                            )
                        // Only generate AI title and tags in the background when using the included
                        // Cloudflare Workers AI provider. Skip non-Cloudflare / BYOK providers so we
                        // never waste users' paid API tokens just to create a title and tags.
                        val currentChatSettings = chatRepository.chatSettings.first()
                        if (currentChatSettings.autoTitleAndTagging &&
                            currentChatSettings.provider == ChatProvider.CLOUDFLARE_DEMO
                        ) {
                            snippetMetadataEnricher.scheduleEnrichment(
                                snippetId = snippetId,
                                initialTitle = title,
                            )
                        }
                        snackbarMessage = "Saved to Notebook"
                    }
                }
            }

            is ChatEvent.OpenInEditor -> {
                activePlaygroundExecution = null
                runnabilityPromptTarget = null
                navigator.goTo(SnippetEditorScreen(seedCode = event.code))
            }

            is ChatEvent.RunCodeBlock -> {
                if (!playgroundSettings.isEnabled) return@ChatState
                val isSupported =
                    playgroundRepository.isLanguageSupported(event.language) ||
                        playgroundAttributions.findForLanguage(event.language) != null
                if (!isSupported) return@ChatState

                val checkResult = PlaygroundRunnabilityChecker.check(event.code, event.language)
                if (checkResult?.status == RunnabilityStatus.MISSING_ENTRY_POINT) {
                    runnabilityPromptTarget =
                        RunnabilityPromptTarget(
                            code = event.code,
                            language = event.language,
                            result = checkResult,
                        )
                } else {
                    if (!playgroundRepository.isNetworkOnline()) {
                        snackbarMessage = "Cannot run code while offline. Check your internet connection."
                    } else {
                        val matchedAttribution = playgroundAttributions.findForLanguage(event.language)
                        activePlaygroundExecution =
                            ChatPlaygroundExecution(
                                code = event.code,
                                language = event.language,
                                isExecuting = true,
                                result = null,
                                attributionNotice = matchedAttribution?.attributionNotice,
                                upstreamUrl = matchedAttribution?.upstreamUrl,
                            )
                        coroutineScope.launch {
                            val result =
                                playgroundRepository.executeCode(
                                    code = event.code,
                                    language = event.language,
                                    bypassCache = false,
                                )
                            activePlaygroundExecution =
                                activePlaygroundExecution?.copy(
                                    isExecuting = false,
                                    result = result,
                                )
                        }
                    }
                }
            }

            is ChatEvent.RunCodeBlockAnyway -> {
                runnabilityPromptTarget = null
                if (!playgroundSettings.isEnabled) return@ChatState
                if (!playgroundRepository.isNetworkOnline()) {
                    snackbarMessage = "Cannot run code while offline. Check your internet connection."
                } else {
                    val matchedAttribution = playgroundAttributions.findForLanguage(event.language)
                    activePlaygroundExecution =
                        ChatPlaygroundExecution(
                            code = event.code,
                            language = event.language,
                            isExecuting = true,
                            result = null,
                            attributionNotice = matchedAttribution?.attributionNotice,
                            upstreamUrl = matchedAttribution?.upstreamUrl,
                        )
                    coroutineScope.launch {
                        val result =
                            playgroundRepository.executeCode(
                                code = event.code,
                                language = event.language,
                                bypassCache = false,
                            )
                        activePlaygroundExecution =
                            activePlaygroundExecution?.copy(
                                isExecuting = false,
                                result = result,
                            )
                    }
                }
            }

            ChatEvent.DismissRunnabilityDialog -> {
                runnabilityPromptTarget = null
            }

            is ChatEvent.AskAiToMakeRunnable -> {
                runnabilityPromptTarget = null
                val langDisplay = PlaygroundLanguage.fromLanguage(event.language)?.displayName ?: event.language
                val followUp =
                    "Wrap this $langDisplay snippet in a complete runnable example " +
                        "with a `main` entry point and sample output:\n" +
                        "```${event.language}\n${event.code}\n```"
                startStreamingPrompt(followUp, languageOverride = event.language)
            }

            is ChatEvent.AskAiToFixError -> {
                activePlaygroundExecution = null
                val langDisplay = PlaygroundLanguage.fromLanguage(event.language)?.displayName ?: event.language
                val followUp =
                    "This $langDisplay snippet failed to run with the following error. " +
                        "Explain why and provide a fixed, runnable version:\n" +
                        "```${event.language}\n${event.code}\n```\n\nError:\n```\n${event.diagnostic}\n```"
                startStreamingPrompt(followUp, languageOverride = event.language)
            }

            is ChatEvent.RerunPlayground -> {
                val current = activePlaygroundExecution ?: return@ChatState
                if (current.isExecuting) return@ChatState
                if (!playgroundRepository.isNetworkOnline()) {
                    snackbarMessage = "Cannot run code while offline. Check your internet connection."
                } else {
                    activePlaygroundExecution = current.copy(isExecuting = true, result = null)
                    coroutineScope.launch {
                        val result =
                            playgroundRepository.executeCode(
                                code = current.code,
                                language = current.language,
                                bypassCache = event.bypassCache,
                            )
                        activePlaygroundExecution =
                            activePlaygroundExecution?.copy(
                                isExecuting = false,
                                result = result,
                            )
                    }
                }
            }

            ChatEvent.DismissPlaygroundSheet -> {
                activePlaygroundExecution = null
            }

            ChatEvent.OpenAiTutorSettings -> {
                navigator.goTo(AiTutorSettingsScreen)
            }
        }
    }
}
