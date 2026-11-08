package dev.hossain.hilight.feature.chat

import androidx.compose.runtime.Composable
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
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.MarkdownStreamSegmenter
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.snippetFingerprint
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.UUID

@CircuitInject(ChatScreen::class, AppScope::class)
@Composable
fun ChatPresenter(
    navigator: Navigator,
    chatRepository: ChatRepository,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
): ChatState {
    val coroutineScope = rememberCoroutineScope()
    val chatSettings by chatRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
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

    var messages by remember { mutableStateOf(emptyList<ChatUiMessage>()) }
    var currentInput by rememberSaveable { mutableStateOf("") }
    var selectedLanguage by rememberSaveable { mutableStateOf<String?>(null) }
    var isStreaming by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var activeJob by remember { mutableStateOf<Job?>(null) }

    fun startStreamingPrompt(
        prompt: String,
        languageOverride: String? = null,
    ) {
        val trimmedPrompt = prompt.trim()
        if (trimmedPrompt.isEmpty() || isStreaming) return

        val lang = languageOverride ?: selectedLanguage
        val userMsg =
            ChatUiMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                rawText = trimmedPrompt,
                segments = listOf(ChatSegment.Prose(trimmedPrompt)),
                isStreaming = false,
            )

        val assistantId = UUID.randomUUID().toString()
        val assistantMsg =
            ChatUiMessage(
                id = assistantId,
                isUser = false,
                rawText = "",
                segments = emptyList(),
                isStreaming = true,
            )

        val priorHistory =
            messages
                .filter { it.rawText.isNotBlank() }
                .map {
                    ChatMessage(
                        id = it.id,
                        role = if (it.isUser) ChatRole.USER else ChatRole.ASSISTANT,
                        content = it.rawText,
                    )
                }

        messages = messages + userMsg + assistantMsg
        currentInput = ""
        errorMessage = null
        isStreaming = true

        activeJob =
            coroutineScope.launch {
                chatRepository
                    .sendPrompt(
                        prompt = trimmedPrompt,
                        language = lang,
                        conversationHistory = priorHistory,
                    ).catch { throwable ->
                        isStreaming = false
                        errorMessage = throwable.message ?: "Failed to connect to AI assistant"
                        messages =
                            messages.map { msg ->
                                if (msg.id == assistantId) {
                                    msg.copy(isStreaming = false)
                                } else {
                                    msg
                                }
                            }
                    }.collect { accumulatedText ->
                        val segments = MarkdownStreamSegmenter.parse(accumulatedText)
                        messages =
                            messages.map { msg ->
                                if (msg.id == assistantId) {
                                    msg.copy(
                                        rawText = accumulatedText,
                                        segments = segments,
                                        isStreaming = true,
                                    )
                                } else {
                                    msg
                                }
                            }
                    }

                messages =
                    messages.map { msg ->
                        if (msg.id == assistantId) {
                            msg.copy(isStreaming = false)
                        } else {
                            msg
                        }
                    }
                isStreaming = false
            }
    }

    return ChatState(
        messages = messages,
        currentInput = currentInput,
        selectedLanguage = selectedLanguage,
        isStreaming = isStreaming,
        errorMessage = errorMessage,
        snackbarMessage = snackbarMessage,
        providerSubtitle = providerSubtitle,
        savedSnippetFingerprints = savedSnippetFingerprints,
        appearanceSettings = appearanceSettings,
    ) { event ->
        when (event) {
            is ChatEvent.UpdateInput -> {
                currentInput = event.input
            }

            is ChatEvent.SelectLanguage -> {
                selectedLanguage = event.language
            }

            ChatEvent.SendMessage -> {
                startStreamingPrompt(currentInput)
            }

            ChatEvent.StopStreaming -> {
                activeJob?.cancel()
                isStreaming = false
                messages =
                    messages.map { msg ->
                        if (msg.isStreaming) msg.copy(isStreaming = false) else msg
                    }
            }

            ChatEvent.ClearConversation -> {
                activeJob?.cancel()
                isStreaming = false
                messages = emptyList()
                errorMessage = null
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
                        snackbarMessage = "Saved to Notebook"
                    }
                }
            }

            is ChatEvent.OpenInEditor -> {
                navigator.goTo(SnippetEditorScreen(seedCode = event.code))
            }

            ChatEvent.OpenAiTutorSettings -> {
                navigator.goTo(AiTutorSettingsScreen)
            }
        }
    }
}
