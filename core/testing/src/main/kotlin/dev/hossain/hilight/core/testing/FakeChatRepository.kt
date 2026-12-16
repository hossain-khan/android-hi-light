package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.ChatRepository
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.ChatThreadSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * In-memory [ChatRepository] fake supporting thread persistence, search, pinning, pruning, and custom stream responses.
 */
class FakeChatRepository(
    initialSettings: ChatSettings = ChatSettings.Default,
) : ChatRepository {
    private val settingsFlow = MutableStateFlow(initialSettings)
    private val threadsFlow = MutableStateFlow<Map<String, ChatThread>>(emptyMap())
    private val messagesFlow = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    var promptHandler: (
        prompt: String,
        language: String?,
        conversationHistory: List<ChatMessage>,
        sessionId: String?,
    ) -> Flow<String> = { _, _, _, _ -> flowOf("Fake AI response") }

    var lastPrompt: String? = null
    var lastLanguage: String? = null
    var lastHistory: List<ChatMessage> = emptyList()
    var lastSessionId: String? = null

    override val chatSettings: Flow<ChatSettings> = settingsFlow

    override suspend fun updateChatSettings(settings: ChatSettings) {
        settingsFlow.value = settings
    }

    override fun observeThreads(): Flow<List<ChatThreadSummary>> =
        threadsFlow.map { threads ->
            val messagesByThread = messagesFlow.value
            threads.values
                .sortedWith(compareByDescending<ChatThread> { it.isPinned }.thenByDescending { it.updatedAt })
                .map { thread ->
                    val msgs = messagesByThread[thread.id].orEmpty()
                    ChatThreadSummary(
                        thread = thread,
                        messageCount = msgs.size,
                        lastMessagePreview = msgs.lastOrNull()?.content?.take(140),
                    )
                }
        }

    override fun searchThreads(query: String): Flow<List<ChatThreadSummary>> {
        val trimmed = query.trim().lowercase()
        return observeThreads().map { summaries ->
            if (trimmed.isEmpty()) {
                summaries
            } else {
                summaries.filter { summary ->
                    summary.thread.title
                        .lowercase()
                        .contains(trimmed) ||
                        messagesFlow.value[summary.thread.id]
                            .orEmpty()
                            .any { it.content.lowercase().contains(trimmed) }
                }
            }
        }
    }

    override fun observeThread(threadId: String): Flow<ChatThread?> = threadsFlow.map { it[threadId] }

    override fun observeMessages(threadId: String): Flow<List<ChatMessage>> = messagesFlow.map { it[threadId].orEmpty() }

    override suspend fun createThread(
        title: String,
        language: String?,
    ): ChatThread {
        val now = System.currentTimeMillis()
        val thread =
            ChatThread(
                id = UUID.randomUUID().toString(),
                title = title,
                language = language,
                isPinned = false,
                createdAt = now,
                updatedAt = now,
            )
        threadsFlow.update { it + (thread.id to thread) }
        pruneUnpinned()
        return thread
    }

    override suspend fun saveMessage(
        threadId: String,
        message: ChatMessage,
    ) {
        messagesFlow.update { map ->
            val current = map[threadId].orEmpty().filterNot { it.id == message.id }
            map + (threadId to (current + message))
        }
        threadsFlow.update { map ->
            val existing = map[threadId] ?: return@update map
            map + (threadId to existing.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun renameThread(
        threadId: String,
        title: String,
    ) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        threadsFlow.update { map ->
            val existing = map[threadId] ?: return@update map
            map + (threadId to existing.copy(title = trimmed, updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun updateThreadLanguage(
        threadId: String,
        language: String?,
    ) {
        threadsFlow.update { map ->
            val existing = map[threadId] ?: return@update map
            map + (threadId to existing.copy(language = language, updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun setThreadPinned(
        threadId: String,
        isPinned: Boolean,
    ) {
        threadsFlow.update { map ->
            val existing = map[threadId] ?: return@update map
            map + (threadId to existing.copy(isPinned = isPinned))
        }
        if (!isPinned) {
            pruneUnpinned()
        }
    }

    override suspend fun deleteThread(threadId: String) {
        threadsFlow.update { it - threadId }
        messagesFlow.update { it - threadId }
    }

    override suspend fun deleteUnpinnedThreads() {
        val unpinnedIds =
            threadsFlow.value.values
                .filterNot { it.isPinned }
                .map { it.id }
                .toSet()
        threadsFlow.update { it - unpinnedIds }
        messagesFlow.update { it - unpinnedIds }
    }

    override suspend fun deleteAllThreads() {
        threadsFlow.value = emptyMap()
        messagesFlow.value = emptyMap()
    }

    override fun sendPrompt(
        prompt: String,
        language: String?,
        conversationHistory: List<ChatMessage>,
        sessionId: String?,
    ): Flow<String> {
        lastPrompt = prompt
        lastLanguage = language
        lastHistory = conversationHistory
        lastSessionId = sessionId
        return promptHandler(prompt, language, conversationHistory, sessionId)
    }

    fun seedThread(
        thread: ChatThread,
        messages: List<ChatMessage> = emptyList(),
    ) {
        threadsFlow.update { it + (thread.id to thread) }
        messagesFlow.update { it + (thread.id to messages) }
    }

    private fun pruneUnpinned() {
        val unpinned =
            threadsFlow.value.values
                .filterNot { it.isPinned }
                .sortedByDescending { it.updatedAt }
        if (unpinned.size > ChatRepository.MAX_UNPINNED_THREADS) {
            val toRemove = unpinned.drop(ChatRepository.MAX_UNPINNED_THREADS).map { it.id }.toSet()
            threadsFlow.update { it - toRemove }
            messagesFlow.update { it - toRemove }
        }
    }
}
