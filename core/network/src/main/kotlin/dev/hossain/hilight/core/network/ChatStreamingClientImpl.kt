package dev.hossain.hilight.core.network

import dev.hossain.hilight.core.network.model.ApiErrorResponse
import dev.hossain.hilight.core.network.model.ChatStreamChunkDto
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSource
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * OkHttp-backed implementation of [ChatStreamingClient] for live Server-Sent Events (SSE) AI completions.
 *
 * ### Architectural Decisions & Protocols:
 * 1. **Zero-Dependency SSE Streaming**: Rather than pulling in heavyweight third-party EventSource or SSE
 *    libraries, this client streams directly from OkHttp's [BufferedSource] using [parseSseStream].
 *    It reads incoming UTF-8 lines, filters `data:` prefixes, extracts tokens via [extractTokenFromChunk],
 *    and detects stream termination (`data: [DONE]`).
 * 2. **Dedicated Streaming Timeouts**: Uses a customized [streamingHttpClient] with a 90-second read timeout
 *    and 30-second connect timeout, accommodating the long inter-token pauses characteristic of large LLM
 *    reasoning or high-load generations.
 * 3. **Wire Protocol Normalization**:
 *    - Cloudflare Workers AI: Emits raw JSON stream chunks or direct `response` token fields.
 *    - OpenRouter & OpenCode (OpenAI-compatible): Emits standard `choices[0].delta.content` chunks with
 *      custom headers (`HTTP-Referer`, `X-Title`).
 * 4. **Resilient Error Recovery**:
 *    - Checks HTTP status codes and extracts structured server error messages ([ApiErrorResponse]),
 *      with sensible fallbacks (e.g. HTTP 429 rate limit explanations).
 *    - Handles in-band SSE error JSON payloads (`chunk.error`) and translates them into [ChatApiException].
 * 5. **Cancellation & Thread Safety**: All streaming and model-fetching methods run on [ioDispatcher] and
 *    check coroutine cancellation (`currentCoroutineContext().isActive`) on every SSE chunk to ensure
 *    HTTP connections are closed promptly if the user navigates away or stops generation.
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ChatStreamingClientImpl(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChatStreamingClient {
    private val jsonWithDefaults by lazy {
        Json(json) {
            encodeDefaults = true
        }
    }

    private val streamingHttpClient by lazy {
        okHttpClient
            .newBuilder()
            .readTimeout(90, TimeUnit.SECONDS)
            .connectTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    override fun streamCloudflareChat(
        request: CloudflareChatRequest,
        endpointUrl: String,
    ): Flow<String> =
        flow {
            val jsonBody = json.encodeToString(request)
            val httpRequest =
                Request
                    .Builder()
                    .url(endpointUrl)
                    .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "text/event-stream")
                    .build()

            executeStreamingRequest(httpRequest) { token ->
                emit(token)
            }
        }.flowOn(ioDispatcher)

    override fun streamOpenRouterChat(
        request: OpenRouterChatRequest,
        apiKey: String,
        endpointUrl: String,
    ): Flow<String> =
        flow {
            val jsonBody = jsonWithDefaults.encodeToString(request)
            val requestBuilder =
                Request
                    .Builder()
                    .url(endpointUrl)
                    .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "text/event-stream")

            if (apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $apiKey")
            }
            if (endpointUrl.contains("openrouter.ai")) {
                requestBuilder.addHeader("HTTP-Referer", "https://github.com/hossain-khan/android-hi-light")
                requestBuilder.addHeader("X-Title", "Snippet")
            }
            if (endpointUrl.contains("opencode.ai")) {
                requestBuilder.addHeader(
                    "x-opencode-session",
                    "snippet-" +
                        java.util.UUID
                            .randomUUID()
                            .toString(),
                )
            }

            val httpRequest = requestBuilder.build()

            executeStreamingRequest(httpRequest) { token ->
                emit(token)
            }
        }.flowOn(ioDispatcher)

    override suspend fun fetchOpenRouterModels(apiKey: String): List<dev.hossain.hilight.core.model.AiModelInfo> =
        kotlinx.coroutines.withContext(ioDispatcher) {
            val requestBuilder =
                Request
                    .Builder()
                    .url("https://openrouter.ai/api/v1/models")
                    .get()
                    .addHeader("Accept", "application/json")
            if (apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $apiKey")
            }
            val request = requestBuilder.build()
            val response = streamingHttpClient.newCall(request).execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    val errorBody = resp.body.string()
                    throw ChatApiException(parseErrorMessage(errorBody, resp.code), resp.code)
                }
                val body = resp.body.string()
                val parsed = json.decodeFromString<dev.hossain.hilight.core.network.model.OpenRouterModelsResponseDto>(body)
                parsed.data.map { dto ->
                    val isFree =
                        dto.id.endsWith(":free") ||
                            (dto.pricing?.prompt == "0" && dto.pricing.completion == "0")
                    dev.hossain.hilight.core.model.AiModelInfo(
                        id = dto.id,
                        name = dto.name ?: dto.id,
                        isFree = isFree,
                        contextLength = dto.contextLength,
                        description = dto.description,
                    )
                }
            }
        }

    override suspend fun fetchOpenRouterKeyInfo(apiKey: String): dev.hossain.hilight.core.model.ProviderAccountInfo =
        kotlinx.coroutines.withContext(ioDispatcher) {
            if (apiKey.isBlank()) {
                return@withContext dev.hossain.hilight.core.model.ProviderAccountInfo(
                    isValid = false,
                    message = "API key is required",
                )
            }
            val request =
                Request
                    .Builder()
                    .url("https://openrouter.ai/api/v1/auth/key")
                    .get()
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Accept", "application/json")
                    .build()
            try {
                val response = streamingHttpClient.newCall(request).execute()
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        val errorBody = resp.body.string()
                        return@withContext dev.hossain.hilight.core.model.ProviderAccountInfo(
                            isValid = false,
                            message = parseErrorMessage(errorBody, resp.code),
                        )
                    }
                    val body = resp.body.string()
                    val parsed = json.decodeFromString<dev.hossain.hilight.core.network.model.OpenRouterAuthKeyResponseDto>(body)
                    val data = parsed.data
                    dev.hossain.hilight.core.model.ProviderAccountInfo(
                        isValid = true,
                        label = data?.label,
                        creditRemaining = data?.limitRemaining,
                        isFreeTier = data?.isFreeTier ?: false,
                    )
                }
            } catch (e: Exception) {
                dev.hossain.hilight.core.model.ProviderAccountInfo(
                    isValid = false,
                    message = e.message ?: "Failed to validate key",
                )
            }
        }

    override suspend fun fetchOpenCodeModels(
        apiKey: String,
        endpointUrl: String,
    ): List<dev.hossain.hilight.core.model.AiModelInfo> =
        kotlinx.coroutines.withContext(ioDispatcher) {
            val modelsUrl =
                if (endpointUrl.endsWith("/chat/completions")) {
                    endpointUrl.removeSuffix("/chat/completions") + "/models"
                } else if (endpointUrl.endsWith("/models")) {
                    endpointUrl
                } else {
                    endpointUrl.trimEnd('/') + "/models"
                }

            val requestBuilder =
                Request
                    .Builder()
                    .url(modelsUrl)
                    .get()
                    .addHeader("Accept", "application/json")
            if (apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $apiKey")
            }
            val request = requestBuilder.build()
            val response = streamingHttpClient.newCall(request).execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    val errorBody = resp.body.string()
                    throw ChatApiException(parseErrorMessage(errorBody, resp.code), resp.code)
                }
                val body = resp.body.string()
                val parsed = json.decodeFromString<dev.hossain.hilight.core.network.model.OpenCodeModelsResponseDto>(body)
                parsed.data.map { dto ->
                    dev.hossain.hilight.core.model.AiModelInfo(
                        id = dto.id,
                        name = dto.id,
                        isFree = false,
                        description = "Provided by ${dto.ownedBy ?: "OpenCode"}",
                    )
                }
            }
        }

    private suspend fun executeStreamingRequest(
        request: Request,
        onToken: suspend (String) -> Unit,
    ) {
        val call = streamingHttpClient.newCall(request)
        try {
            val response = call.execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    val errorBody = resp.body.string()
                    val errorMessage = parseErrorMessage(errorBody, resp.code)
                    throw ChatApiException(errorMessage, resp.code)
                }

                val contentType = resp.header("Content-Type")
                if (contentType != null && !contentType.contains("text/event-stream")) {
                    val bodyString = resp.body.string()
                    val token = extractTokenFromChunk(bodyString)
                    if (!token.isNullOrEmpty()) {
                        onToken(token)
                    }
                } else {
                    val body = resp.body
                    parseSseStream(body.source(), onToken)
                }
            }
        } catch (e: IOException) {
            throw ChatApiException("Network connection error: ${e.message ?: "Unknown error"}", cause = e)
        }
    }

    internal suspend fun parseSseStream(
        source: BufferedSource,
        onToken: suspend (String) -> Unit,
    ) {
        while (!source.exhausted() && currentCoroutineContext().isActive) {
            val line = source.readUtf8Line() ?: break
            if (line.startsWith("data:")) {
                val data = line.removePrefix("data:").trim()
                if (data == "[DONE]") {
                    break
                }
                if (data.isEmpty()) {
                    continue
                }

                val token = extractTokenFromChunk(data)
                if (!token.isNullOrEmpty()) {
                    onToken(token)
                }
            }
        }
    }

    internal fun extractTokenFromChunk(data: String): String? =
        try {
            val chunk = json.decodeFromString<ChatStreamChunkDto>(data)
            chunk.error?.let { err ->
                val errorMsg =
                    when (err) {
                        is JsonPrimitive -> err.content
                        is JsonObject -> err["message"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: err.toString()
                        else -> err.toString()
                    }
                throw ChatApiException(errorMsg)
            }
            chunk.choices
                ?.firstOrNull()
                ?.delta
                ?.content
                ?: chunk.choices
                    ?.firstOrNull()
                    ?.message
                    ?.content
                ?: chunk.response
        } catch (e: SerializationException) {
            null
        }

    private fun parseErrorMessage(
        errorBody: String,
        statusCode: Int,
    ): String =
        try {
            json.decodeFromString<ApiErrorResponse>(errorBody).error
        } catch (e: Exception) {
            if (statusCode == 429) {
                "Daily learning limit reached. Please try again tomorrow."
            } else if (errorBody.isNotBlank()) {
                errorBody
            } else {
                "Request failed with HTTP $statusCode"
            }
        }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
