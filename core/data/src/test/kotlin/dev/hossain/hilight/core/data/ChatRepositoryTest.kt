package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.network.ChatStreamingClient
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ChatRepositoryTest {
    private val testDispatcher = StandardTestDispatcher()
    private val settingsFlow = MutableStateFlow(ChatSettings.Default)

    private val fakeSettingsRepo =
        object : ChatSettingsRepository {
            override val settings: Flow<ChatSettings> = settingsFlow

            override suspend fun setProvider(provider: ChatProvider) {
                settingsFlow.value = settingsFlow.value.copy(provider = provider)
            }

            override suspend fun setApiKey(apiKey: String) {
                settingsFlow.value = settingsFlow.value.copy(apiKey = apiKey)
            }

            override suspend fun setCustomModel(model: String) {
                settingsFlow.value = settingsFlow.value.copy(customModel = model)
            }

            override suspend fun setCustomEndpointUrl(url: String) {
                settingsFlow.value = settingsFlow.value.copy(customEndpointUrl = url)
            }

            override suspend fun updateSettings(settings: ChatSettings) {
                settingsFlow.value = settings
            }
        }

    private var lastCloudflareRequest: CloudflareChatRequest? = null
    private var lastOpenRouterRequest: OpenRouterChatRequest? = null

    private val fakeStreamingClient =
        object : ChatStreamingClient {
            override fun streamCloudflareChat(
                request: CloudflareChatRequest,
                endpointUrl: String,
            ): Flow<String> {
                lastCloudflareRequest = request
                return flowOf("Hello", " ", "World")
            }

            override fun streamOpenRouterChat(
                request: OpenRouterChatRequest,
                apiKey: String,
                endpointUrl: String,
            ): Flow<String> {
                lastOpenRouterRequest = request
                return flowOf("Open", "Router")
            }
        }

    private lateinit var repository: ChatRepositoryImpl

    @Before
    fun setup() {
        lastCloudflareRequest = null
        lastOpenRouterRequest = null
        settingsFlow.value = ChatSettings.Default
        repository =
            ChatRepositoryImpl(
                chatSettingsRepository = fakeSettingsRepo,
                chatStreamingClient = fakeStreamingClient,
                ioDispatcher = testDispatcher,
            )
    }

    @Test
    fun sendPrompt_cloudflareDemo_accumulatesTokens() =
        runTest(testDispatcher) {
            val history =
                listOf(
                    ChatMessage("1", ChatRole.USER, "Hi"),
                    ChatMessage("2", ChatRole.ASSISTANT, "Hello"),
                )

            repository
                .sendPrompt(
                    prompt = "Write code",
                    language = "kotlin",
                    conversationHistory = history,
                ).test {
                    assertThat(awaitItem()).isEqualTo("Hello")
                    assertThat(awaitItem()).isEqualTo("Hello ")
                    assertThat(awaitItem()).isEqualTo("Hello World")
                    awaitComplete()
                }

            assertThat(lastCloudflareRequest).isNotNull()
            assertThat(lastCloudflareRequest?.prompt).isEqualTo("Write code")
            assertThat(lastCloudflareRequest?.language).isEqualTo("kotlin")
            assertThat(lastCloudflareRequest?.conversationHistory).hasSize(2)
        }

    @Test
    fun sendPrompt_openRouterByok_accumulatesTokens() =
        runTest(testDispatcher) {
            settingsFlow.value =
                ChatSettings(
                    provider = ChatProvider.OPENROUTER_BYOK,
                    apiKey = "sk-test-key",
                    customModel = "model-1",
                )

            repository
                .sendPrompt(
                    prompt = "Explain generics",
                    language = "rust",
                ).test {
                    assertThat(awaitItem()).isEqualTo("Open")
                    assertThat(awaitItem()).isEqualTo("OpenRouter")
                    awaitComplete()
                }

            assertThat(lastOpenRouterRequest).isNotNull()
            assertThat(lastOpenRouterRequest?.model).isEqualTo("model-1")
            // System message + user message
            assertThat(lastOpenRouterRequest?.messages).hasSize(2)
            assertThat(lastOpenRouterRequest?.messages?.first()?.role).isEqualTo("system")
            assertThat(lastOpenRouterRequest?.messages?.last()?.content).isEqualTo("Explain generics")
        }
}
