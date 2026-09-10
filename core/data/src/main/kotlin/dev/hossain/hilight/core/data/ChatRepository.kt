package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatSettings
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    val chatSettings: Flow<ChatSettings>

    suspend fun updateChatSettings(settings: ChatSettings)

    /**
     * Sends a chat prompt and returns a Flow of accumulated response text.
     */
    fun sendPrompt(
        prompt: String,
        language: String? = null,
        conversationHistory: List<ChatMessage> = emptyList(),
        sessionId: String? = null,
    ): Flow<String>
}
