package dev.hossain.hilight.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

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
    val conversationHistory: List<ChatMessageDto> = emptyList(),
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
    val error: JsonElement? = null,
)

@Serializable
data class ChatChoiceDto(
    @SerialName("delta")
    val delta: ChatDeltaDto? = null,
    @SerialName("message")
    val message: ChatDeltaDto? = null,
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

/**
 * OpenRouter models response (`/api/v1/models`).
 */
@Serializable
data class OpenRouterModelsResponseDto(
    @SerialName("data")
    val data: List<OpenRouterModelDto> = emptyList(),
)

@Serializable
data class OpenRouterModelDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("context_length")
    val contextLength: Int? = null,
    @SerialName("pricing")
    val pricing: OpenRouterPricingDto? = null,
)

@Serializable
data class OpenRouterPricingDto(
    @SerialName("prompt")
    val prompt: String? = null,
    @SerialName("completion")
    val completion: String? = null,
)

/**
 * OpenRouter auth key response (`/api/v1/auth/key`).
 */
@Serializable
data class OpenRouterAuthKeyResponseDto(
    @SerialName("data")
    val data: OpenRouterKeyDataDto? = null,
)

@Serializable
data class OpenRouterKeyDataDto(
    @SerialName("label")
    val label: String? = null,
    @SerialName("limit")
    val limit: Double? = null,
    @SerialName("limit_remaining")
    val limitRemaining: Double? = null,
    @SerialName("usage")
    val usage: Double? = null,
    @SerialName("is_free_tier")
    val isFreeTier: Boolean = false,
)

/**
 * OpenCode / OpenAI-compatible `/v1/models` response.
 */
@Serializable
data class OpenCodeModelsResponseDto(
    @SerialName("data")
    val data: List<OpenCodeModelDto> = emptyList(),
)

@Serializable
data class OpenCodeModelDto(
    @SerialName("id")
    val id: String,
    @SerialName("object")
    val objectType: String? = null,
    @SerialName("owned_by")
    val ownedBy: String? = null,
)
