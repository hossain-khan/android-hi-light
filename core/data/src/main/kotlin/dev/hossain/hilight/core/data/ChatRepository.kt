package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.ChatThreadSummary
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    val chatSettings: Flow<ChatSettings>

    suspend fun updateChatSettings(settings: ChatSettings)

    /**
     * Observes all persisted chat threads ordered by pinned status and last update time.
     */
    fun observeThreads(): Flow<List<ChatThreadSummary>>

    /**
     * Searches persisted chat threads by title or message content.
     */
    fun searchThreads(query: String): Flow<List<ChatThreadSummary>>

    /**
     * Observes a single thread's metadata by [threadId].
     */
    fun observeThread(threadId: String): Flow<ChatThread?>

    /**
     * Observes all persisted messages belonging to [threadId] in chronological order.
     */
    fun observeMessages(threadId: String): Flow<List<ChatMessage>>

    /**
     * Creates a new persisted thread and prunes old unpinned threads beyond [MAX_UNPINNED_THREADS].
     */
    suspend fun createThread(
        title: String,
        language: String? = null,
    ): ChatThread

    /**
     * Persists a message inside [threadId] and refreshes the thread's update timestamp.
     */
    suspend fun saveMessage(
        threadId: String,
        message: ChatMessage,
    )

    suspend fun renameThread(
        threadId: String,
        title: String,
    )

    suspend fun updateThreadLanguage(
        threadId: String,
        language: String?,
    )

    suspend fun setThreadPinned(
        threadId: String,
        isPinned: Boolean,
    )

    suspend fun deleteThread(threadId: String)

    suspend fun deleteUnpinnedThreads()

    suspend fun deleteAllThreads()

    /**
     * Sends a chat prompt and returns a Flow of accumulated response text.
     */
    fun sendPrompt(
        prompt: String,
        language: String? = null,
        conversationHistory: List<ChatMessage> = emptyList(),
        sessionId: String? = null,
    ): Flow<String>

    companion object {
        const val MAX_UNPINNED_THREADS = 50
        const val MAX_CONTEXT_MESSAGES = 20
    }
}
