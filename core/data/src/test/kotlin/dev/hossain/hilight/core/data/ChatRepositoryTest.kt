package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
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
    private var lastOpenRouterApiKey: String? = null
    private var lastOpenRouterEndpoint: String? = null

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
                lastOpenRouterApiKey = apiKey
                lastOpenRouterEndpoint = endpointUrl
                return flowOf("Open", "Router")
            }

            override suspend fun fetchOpenRouterModels(apiKey: String): List<AiModelInfo> = emptyList()

            override suspend fun fetchOpenRouterKeyInfo(apiKey: String): ProviderAccountInfo =
                ProviderAccountInfo(isValid = true, label = "Test Key")

            override suspend fun fetchOpenCodeModels(
                apiKey: String,
                endpointUrl: String,
            ): List<AiModelInfo> = emptyList()
        }

    private lateinit var repository: ChatRepositoryImpl

    @Before
    fun setup() {
        lastCloudflareRequest = null
        lastOpenRouterRequest = null
        lastOpenRouterApiKey = null
        lastOpenRouterEndpoint = null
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
    fun sendPrompt_cloudflareDemo_withEmptyHistory_sendsEmptyList() =
        runTest(testDispatcher) {
            repository
                .sendPrompt(
                    prompt = "Hello AI",
                    language = "rust",
                    conversationHistory = emptyList(),
                ).test {
                    assertThat(awaitItem()).isEqualTo("Hello")
                    assertThat(awaitItem()).isEqualTo("Hello ")
                    assertThat(awaitItem()).isEqualTo("Hello World")
                    awaitComplete()
                }

            assertThat(lastCloudflareRequest).isNotNull()
            assertThat(lastCloudflareRequest?.conversationHistory).isNotNull()
            assertThat(lastCloudflareRequest?.conversationHistory).isEmpty()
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
            assertThat(lastOpenRouterApiKey).isEqualTo("sk-test-key")
            assertThat(lastOpenRouterEndpoint).isEqualTo(ChatStreamingClient.DEFAULT_OPENROUTER_URL)
            // System message + user message
            assertThat(lastOpenRouterRequest?.messages).hasSize(2)
            assertThat(lastOpenRouterRequest?.messages?.first()?.role).isEqualTo("system")
            assertThat(lastOpenRouterRequest?.messages?.last()?.content).isEqualTo("Explain generics")
        }

    @Test
    fun sendPrompt_opencodeByok_routesToOpenCodeEndpoint() =
        runTest(testDispatcher) {
            settingsFlow.value =
                ChatSettings(
                    provider = ChatProvider.OPENCODE_BYOK,
                    apiKey = "opencode-key-123",
                    customModel = "",
                )

            repository
                .sendPrompt(
                    prompt = "Explain async in Kotlin",
                    language = "kotlin",
                ).test {
                    assertThat(awaitItem()).isEqualTo("Open")
                    assertThat(awaitItem()).isEqualTo("OpenRouter")
                    awaitComplete()
                }

            assertThat(lastOpenRouterRequest).isNotNull()
            assertThat(lastOpenRouterRequest?.model).isEqualTo(ChatSettings.DEFAULT_OPENCODE_MODEL)
            assertThat(lastOpenRouterApiKey).isEqualTo("opencode-key-123")
            assertThat(lastOpenRouterEndpoint).isEqualTo(ChatStreamingClient.DEFAULT_OPENCODE_URL)
        }

    @Test
    fun sendPrompt_customEndpoint_usesProvidedEndpoint() =
        runTest(testDispatcher) {
            settingsFlow.value =
                ChatSettings(
                    provider = ChatProvider.CUSTOM,
                    apiKey = "custom-key",
                    customModel = "llama3.2",
                    customEndpointUrl = "http://localhost:11434/v1/chat/completions",
                )

            repository
                .sendPrompt(
                    prompt = "Hello custom",
                ).test {
                    assertThat(awaitItem()).isEqualTo("Open")
                    assertThat(awaitItem()).isEqualTo("OpenRouter")
                    awaitComplete()
                }

            assertThat(lastOpenRouterRequest?.model).isEqualTo("llama3.2")
            assertThat(lastOpenRouterApiKey).isEqualTo("custom-key")
            assertThat(lastOpenRouterEndpoint).isEqualTo("http://localhost:11434/v1/chat/completions")
        }
}
