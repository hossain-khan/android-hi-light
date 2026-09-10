package dev.hossain.hilight.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Message in conversation history for chat API requests.
 */
@Serializable
data class ChatMessageDto(
    @SerialName("role")
    val role: String,
    @SerialName("content")
    val content: String,
)

/**
 * Request body for the Cloudflare AI coding tutor API (`/api/ai-code-chat`).
 */
@Serializable
data class CloudflareChatRequest(
    @SerialName("prompt")
    val prompt: String,
    @SerialName("language")
    val language: String? = null,
    @SerialName("conversationHistory")
    val conversationHistory: List<ChatMessageDto>? = null,
    @SerialName("sessionId")
    val sessionId: String? = null,
)

/**
 * Request body for OpenRouter and OpenAI-compatible `/v1/chat/completions` API.
 */
@Serializable
data class OpenRouterChatRequest(
    @SerialName("model")
    val model: String,
    @SerialName("stream")
    val stream: Boolean = true,
    @SerialName("messages")
    val messages: List<ChatMessageDto>,
)

/**
 * Parsed SSE chunk from Cloudflare Workers AI, OpenRouter, or OpenAI.
 */
@Serializable
data class ChatStreamChunkDto(
    @SerialName("choices")
    val choices: List<ChatChoiceDto>? = null,
    @SerialName("response")
    val response: String? = null,
    @SerialName("error")
    val error: String? = null,
)

@Serializable
data class ChatChoiceDto(
    @SerialName("delta")
    val delta: ChatDeltaDto? = null,
    @SerialName("finish_reason")
    val finishReason: String? = null,
)

@Serializable
data class ChatDeltaDto(
    @SerialName("content")
    val content: String? = null,
    @SerialName("role")
    val role: String? = null,
)

/**
 * Error response payload returned by API endpoints.
 */
@Serializable
data class ApiErrorResponse(
    @SerialName("error")
    val error: String,
)
