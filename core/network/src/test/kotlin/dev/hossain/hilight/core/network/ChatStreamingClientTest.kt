package dev.hossain.hilight.core.network

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ChatStreamingClientTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    private lateinit var client: ChatStreamingClientImpl

    @Before
    fun setup() {
        client =
            ChatStreamingClientImpl(
                okHttpClient = OkHttpClient(),
                json = json,
            )
    }

    @Test
    fun extractTokenFromChunk_openAiChoicesFormat_extractsContent() {
        val jsonChunk = """{"choices":[{"delta":{"content":"fun main()","role":"assistant"},"finish_reason":null}]}"""
        val token = client.extractTokenFromChunk(jsonChunk)
        assertThat(token).isEqualTo("fun main()")
    }

    @Test
    fun extractTokenFromChunk_reasoningChunkWithNullContent_returnsNull() {
        val jsonChunk = """{"choices":[{"delta":{"content":null,"reasoning":"thinking"},"finish_reason":null}]}"""
        val token = client.extractTokenFromChunk(jsonChunk)
        assertThat(token).isNull()
    }

    @Test
    fun extractTokenFromChunk_workersAiResponseFormat_extractsResponse() {
        val jsonChunk = """{"response":"Hello from Workers AI"}"""
        val token = client.extractTokenFromChunk(jsonChunk)
        assertThat(token).isEqualTo("Hello from Workers AI")
    }

    @Test
    fun extractTokenFromChunk_errorInChunk_throwsChatApiException() {
        val jsonChunk = """{"error":"Daily learning limit reached. Please try again tomorrow."}"""
        val exception =
            assertThrows(ChatApiException::class.java) {
                client.extractTokenFromChunk(jsonChunk)
            }
        assertThat(exception.message).contains("Daily learning limit reached")
    }

    @Test
    fun extractTokenFromChunk_errorObjectInChunk_throwsChatApiException() {
        val jsonChunk = """{"error":{"message":"Model not found","code":404}}"""
        val exception =
            assertThrows(ChatApiException::class.java) {
                client.extractTokenFromChunk(jsonChunk)
            }
        assertThat(exception.message).contains("Model not found")
    }

    @Test
    fun extractTokenFromChunk_nonStreamingMessageChoice_extractsContent() {
        val jsonChunk = """{"choices":[{"message":{"content":"Hello world","role":"assistant"},"finish_reason":"stop"}]}"""
        val token = client.extractTokenFromChunk(jsonChunk)
        assertThat(token).isEqualTo("Hello world")
    }

    @Test
    fun extractTokenFromChunk_invalidJson_returnsNull() {
        val token = client.extractTokenFromChunk("invalid json")
        assertThat(token).isNull()
    }

    @Test
    fun parseSseStream_streamsMultipleChunksAndStopsAtDone() =
        runTest {
            val ssePayload =
                """
                data: {"choices":[{"delta":{"content":"fun "}}]}
                
                data: {"choices":[{"delta":{"content":"hello() "}}]}
                
                data: {"choices":[{"delta":{"content":"{}"}}]}
                
                data: [DONE]
                
                data: {"choices":[{"delta":{"content":"unreachable"}}]}
                """.trimIndent()

            val buffer = Buffer().writeUtf8(ssePayload)
            val tokens = mutableListOf<String>()

            client.parseSseStream(buffer) { token ->
                tokens.add(token)
            }

            assertThat(tokens).containsExactly("fun ", "hello() ", "{}").inOrder()
        }

    @Test
    fun parseSseStream_ignoresEmptyDataAndBlankLines() =
        runTest {
            val ssePayload =
                """
                : keep-alive comment
                
                data:
                
                data: {"choices":[{"delta":{"content":"valid"}}]}
                
                data: [DONE]
                """.trimIndent()

            val buffer = Buffer().writeUtf8(ssePayload)
            val tokens = mutableListOf<String>()

            client.parseSseStream(buffer) { token ->
                tokens.add(token)
            }

            assertThat(tokens).containsExactly("valid")
        }
}
