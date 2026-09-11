package dev.hossain.hilight.core.network

import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import kotlinx.coroutines.flow.Flow

/**
 * Streaming client for AI chat completions via Server-Sent Events (SSE)
 * and provider model discovery.
 */
interface ChatStreamingClient {
    /**
     * Streams response tokens from Cloudflare AI coding tutor API.
     *
     * @param request The chat request payload.
     * @param endpointUrl Optional override for the endpoint URL (defaults to production).
     * @return Flow emitting each content token string as it arrives from the SSE stream.
     */
    fun streamCloudflareChat(
        request: CloudflareChatRequest,
        endpointUrl: String = DEFAULT_CLOUDFLARE_URL,
    ): Flow<String>

    /**
     * Streams response tokens from OpenRouter or OpenAI-compatible endpoint.
     *
     * @param request The chat request payload.
     * @param apiKey The API key for authorization.
     * @param endpointUrl The base URL (defaults to OpenRouter completions URL).
     * @return Flow emitting each content token string as it arrives from the SSE stream.
     */
    fun streamOpenRouterChat(
        request: OpenRouterChatRequest,
        apiKey: String,
        endpointUrl: String = DEFAULT_OPENROUTER_URL,
    ): Flow<String>

    /**
     * Fetches models available from OpenRouter.
     */
    suspend fun fetchOpenRouterModels(apiKey: String = ""): List<AiModelInfo>

    /**
     * Fetches key metadata and credit limits from OpenRouter.
     */
    suspend fun fetchOpenRouterKeyInfo(apiKey: String): ProviderAccountInfo

    /**
     * Fetches models available from OpenCode or an OpenAI-compatible endpoint.
     */
    suspend fun fetchOpenCodeModels(
        apiKey: String,
        endpointUrl: String = DEFAULT_OPENCODE_URL,
    ): List<AiModelInfo>

    companion object {
        const val DEFAULT_CLOUDFLARE_URL = dev.hossain.hilight.core.model.ChatSettings.DEFAULT_CLOUDFLARE_URL
        const val DEFAULT_OPENROUTER_URL = dev.hossain.hilight.core.model.ChatSettings.DEFAULT_OPENROUTER_URL
        const val DEFAULT_OPENCODE_URL = dev.hossain.hilight.core.model.ChatSettings.DEFAULT_OPENCODE_URL
    }
}

/**
 * Exception representing an error returned by the AI Chat API or network layer.
 */
class ChatApiException(
    override val message: String,
    val statusCode: Int? = null,
    cause: Throwable? = null,
) : Exception(message, cause)
