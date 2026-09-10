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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSource
import java.io.IOException
import java.util.concurrent.TimeUnit

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ChatStreamingClientImpl(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChatStreamingClient {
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
            val jsonBody = json.encodeToString(request)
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
                requestBuilder.addHeader("X-Title", "HiLight")
            }

            val httpRequest = requestBuilder.build()

            executeStreamingRequest(httpRequest) { token ->
                emit(token)
            }
        }.flowOn(ioDispatcher)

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

                val body = resp.body
                parseSseStream(body.source(), onToken)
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
            if (chunk.error != null) {
                throw ChatApiException(chunk.error)
            }
            chunk.choices
                ?.firstOrNull()
                ?.delta
                ?.content ?: chunk.response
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
