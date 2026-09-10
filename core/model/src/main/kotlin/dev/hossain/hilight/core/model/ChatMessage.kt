package dev.hossain.hilight.core.model

enum class ChatRole {
    USER,
    ASSISTANT,
}

data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
)

sealed interface ChatSegment {
    data class Prose(
        val text: String,
    ) : ChatSegment

    data class Code(
        val language: String?,
        val code: String,
        val isComplete: Boolean,
    ) : ChatSegment
}
