package dev.hossain.hilight.feature.chat

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatThreadSummary
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundRunnabilityResult

/**
 * Code context pre-attached when launching AI Chat from Snippet Detail, Editor, or Gist Detail.
 */
data class AttachedCodeContext(
    val title: String?,
    val code: String,
    val language: String?,
    val lineCount: Int,
    val isTruncated: Boolean = false,
)

/**
 * Pending confirmation when a user taps Run on a code block that lacks a `main()` entry point.
 */
data class RunnabilityPromptTarget(
    val code: String,
    val language: String,
    val result: PlaygroundRunnabilityResult,
)

/**
 * Active Code Playground execution state presented in [PlaygroundOutputBottomSheet].
 */
data class ChatPlaygroundExecution(
    val code: String,
    val language: String,
    val isExecuting: Boolean,
    val result: PlaygroundExecutionResult? = null,
    val attributionNotice: String? = null,
    val upstreamUrl: String? = null,
)

/**
 * UI representation of a chat message.
 */
data class ChatUiMessage(
    val id: String,
    val isUser: Boolean,
    val rawText: String,
    val segments: List<ChatSegment>,
    val isStreaming: Boolean = false,
)

/**
 * State for the Chat screen.
 */
data class ChatState(
    val activeThreadId: String? = null,
    val activeThreadTitle: String? = null,
    val isActiveThreadPinned: Boolean = false,
    val canNavigateBack: Boolean = false,
    val attachedContext: AttachedCodeContext? = null,
    val threads: List<ChatThreadSummary> = emptyList(),
    val threadSearchQuery: String = "",
    val isHistorySheetVisible: Boolean = false,
    val shareMarkdownPayload: Pair<String, String>? = null,
    val messages: List<ChatUiMessage>,
    val currentInput: String,
    val selectedLanguage: String?,
    val isStreaming: Boolean,
    val errorMessage: String?,
    val snackbarMessage: String?,
    val providerSubtitle: String = "Gemma on Cloudflare AI",
    val savedSnippetFingerprints: Set<String> = emptySet(),
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val isPlaygroundEnabled: Boolean = false,
    val playgroundAttributions: PlaygroundAttributions = PlaygroundAttributions.DEFAULT_ATTRIBUTIONS,
    val runnabilityPromptTarget: RunnabilityPromptTarget? = null,
    val activePlaygroundExecution: ChatPlaygroundExecution? = null,
    val eventSink: (ChatEvent) -> Unit,
) : CircuitUiState

/**
 * Events from the Chat screen.
 */
sealed interface ChatEvent : CircuitUiEvent {
    data class UpdateInput(
        val input: String,
    ) : ChatEvent

    data class SelectLanguage(
        val language: String?,
    ) : ChatEvent

    data object SendMessage : ChatEvent

    data object StopStreaming : ChatEvent

    data object StartNewChat : ChatEvent

    data object NavigateBack : ChatEvent

    data object DismissAttachedContext : ChatEvent

    data class QuickActionClicked(
        val actionLabel: String,
        val prompt: String,
    ) : ChatEvent

    data class SelectThread(
        val threadId: String,
    ) : ChatEvent

    data class RenameThread(
        val threadId: String,
        val newTitle: String,
    ) : ChatEvent

    data class TogglePinThread(
        val threadId: String,
        val isPinned: Boolean,
    ) : ChatEvent

    data class DeleteThread(
        val threadId: String,
    ) : ChatEvent

    data class UpdateThreadSearchQuery(
        val query: String,
    ) : ChatEvent

    data object OpenHistorySheet : ChatEvent

    data object CloseHistorySheet : ChatEvent

    data object ShareActiveThread : ChatEvent

    data object DismissShareMarkdown : ChatEvent

    data object ClearUnpinnedHistory : ChatEvent

    data object ClearAllHistory : ChatEvent

    data object DismissError : ChatEvent

    data object DismissSnackbar : ChatEvent

    data object OpenAiTutorSettings : ChatEvent

    data class ShowSnackbar(
        val message: String,
    ) : ChatEvent

    data class SuggestionClicked(
        val prompt: String,
        val language: String? = null,
    ) : ChatEvent

    data class SaveToNotebook(
        val code: String,
        val language: String?,
    ) : ChatEvent

    data class OpenInEditor(
        val code: String,
    ) : ChatEvent

    data class RunCodeBlock(
        val code: String,
        val language: String,
    ) : ChatEvent

    data class RunCodeBlockAnyway(
        val code: String,
        val language: String,
    ) : ChatEvent

    data object DismissRunnabilityDialog : ChatEvent

    data class AskAiToMakeRunnable(
        val code: String,
        val language: String,
    ) : ChatEvent

    data class AskAiToFixError(
        val code: String,
        val language: String,
        val diagnostic: String,
    ) : ChatEvent

    data class RerunPlayground(
        val bypassCache: Boolean = true,
    ) : ChatEvent

    data object DismissPlaygroundSheet : ChatEvent
}
