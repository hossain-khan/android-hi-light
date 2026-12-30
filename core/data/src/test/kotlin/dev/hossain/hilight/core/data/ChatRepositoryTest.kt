package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.database.ChatDao
import dev.hossain.hilight.core.database.ChatMessageEntity
import dev.hossain.hilight.core.database.ChatThreadEntity
import dev.hossain.hilight.core.database.ChatThreadSummaryRow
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ChatRepositoryTest {
    private val testDispatcher = StandardTestDispatcher()
    private val settingsFlow = MutableStateFlow(ChatSettings.Default)
    private lateinit var fakeChatDao: InMemoryChatDao

    private val fakeSettingsRepo =
        object : ChatSettingsRepository {
            override val settings: Flow<ChatSettings> = settingsFlow

            override suspend fun setProvider(provider: ChatProvider) {
                settingsFlow.value = settingsFlow.value.copy(provider = provider)
            }

            override suspend fun setApiKey(apiKey: String) {
                settingsFlow.value = settingsFlow.value.copy(apiKey = apiKey)
            }

            override suspend fun setProviderApiKey(
                provider: ChatProvider,
                apiKey: String,
            ) {
                val updatedKeys = settingsFlow.value.providerApiKeys.toMutableMap()
                if (apiKey.isBlank()) {
                    updatedKeys.remove(provider)
                } else {
                    updatedKeys[provider] = apiKey
                }
                settingsFlow.value =
                    settingsFlow.value.copy(
                        providerApiKeys = updatedKeys,
                        apiKey = if (settingsFlow.value.provider == provider) apiKey else settingsFlow.value.apiKey,
                    )
            }

            override suspend fun setCustomModel(model: String) {
                settingsFlow.value = settingsFlow.value.copy(customModel = model)
            }

            override suspend fun setCustomEndpointUrl(url: String) {
                settingsFlow.value = settingsFlow.value.copy(customEndpointUrl = url)
            }

            override suspend fun setAutoTitleAndTagging(enabled: Boolean) {
                settingsFlow.value = settingsFlow.value.copy(autoTitleAndTagging = enabled)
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
        fakeChatDao = InMemoryChatDao()
        repository =
            ChatRepositoryImpl(
                chatDao = fakeChatDao,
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
    fun sendPrompt_windowsLongConversationHistoryToMaxContextMessages() =
        runTest(testDispatcher) {
            val longHistory =
                (1..30).map { index ->
                    ChatMessage(
                        id = "msg-$index",
                        role = if (index % 2 == 1) ChatRole.USER else ChatRole.ASSISTANT,
                        content = "Message $index",
                    )
                }

            repository
                .sendPrompt(
                    prompt = "Latest question",
                    language = "kotlin",
                    conversationHistory = longHistory,
                ).test {
                    assertThat(awaitItem()).isEqualTo("Hello")
                    assertThat(awaitItem()).isEqualTo("Hello ")
                    assertThat(awaitItem()).isEqualTo("Hello World")
                    awaitComplete()
                }

            assertThat(lastCloudflareRequest?.conversationHistory).hasSize(ChatRepository.MAX_CONTEXT_MESSAGES)
            assertThat(lastCloudflareRequest?.conversationHistory?.first()?.content).isEqualTo("Message 11")
            assertThat(lastCloudflareRequest?.conversationHistory?.last()?.content).isEqualTo("Message 30")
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

    @Test
    fun createThread_andSaveMessages_persistsAndObservesInOrder() =
        runTest(testDispatcher) {
            val thread = repository.createThread(title = "Kotlin Flows", language = "kotlin")
            repository.saveMessage(thread.id, ChatMessage("m1", ChatRole.USER, "Explain StateFlow"))
            repository.saveMessage(thread.id, ChatMessage("m2", ChatRole.ASSISTANT, "StateFlow holds state."))

            val messages = repository.observeMessages(thread.id).first()
            assertThat(messages.map { it.id }).containsExactly("m1", "m2").inOrder()

            val summaries = repository.observeThreads().first()
            assertThat(summaries).hasSize(1)
            assertThat(summaries.first().thread.title).isEqualTo("Kotlin Flows")
            assertThat(summaries.first().messageCount).isEqualTo(2)
            assertThat(summaries.first().lastMessagePreview).isEqualTo("StateFlow holds state.")
        }

    @Test
    fun createThread_prunesOldUnpinnedThreadsBeyondMaxCap() =
        runTest(testDispatcher) {
            val pinnedThread = repository.createThread(title = "Pinned Thread", language = "rust")
            repository.setThreadPinned(pinnedThread.id, true)

            repeat(ChatRepository.MAX_UNPINNED_THREADS + 5) { idx ->
                repository.createThread(title = "Thread $idx", language = "kotlin")
            }

            val summaries = repository.observeThreads().first()
            val unpinnedCount = summaries.count { !it.thread.isPinned }
            assertThat(unpinnedCount).isEqualTo(ChatRepository.MAX_UNPINNED_THREADS)
            assertThat(summaries.any { it.thread.id == pinnedThread.id }).isTrue()
        }

    @Test
    fun renamePinAndDeleteThread_updatesObservedSummaries() =
        runTest(testDispatcher) {
            val thread = repository.createThread(title = "Initial", language = null)
            repository.renameThread(thread.id, "Renamed Thread")
            repository.setThreadPinned(thread.id, true)

            val updated = repository.observeThread(thread.id).first()
            assertThat(updated?.title).isEqualTo("Renamed Thread")
            assertThat(updated?.isPinned).isTrue()

            repository.deleteThread(thread.id)
            assertThat(repository.observeThreads().first()).isEmpty()
        }

    @Test
    fun deleteUnpinnedThreads_preservesPinnedAndDeleteAllClearsEverything() =
        runTest(testDispatcher) {
            val pinned = repository.createThread(title = "Pinned", language = "kotlin")
            repository.setThreadPinned(pinned.id, true)
            repository.createThread(title = "Unpinned 1", language = "rust")
            repository.createThread(title = "Unpinned 2", language = "go")

            repository.deleteUnpinnedThreads()
            val afterUnpinnedClear = repository.observeThreads().first()
            assertThat(afterUnpinnedClear).hasSize(1)
            assertThat(afterUnpinnedClear.first().thread.id).isEqualTo(pinned.id)

            repository.deleteAllThreads()
            assertThat(repository.observeThreads().first()).isEmpty()
        }
}

private class InMemoryChatDao : ChatDao {
    private val threads = MutableStateFlow<Map<String, ChatThreadEntity>>(emptyMap())
    private val messages = MutableStateFlow<Map<String, List<ChatMessageEntity>>>(emptyMap())

    override fun observeThreadSummaries(): Flow<List<ChatThreadSummaryRow>> =
        threads.map { map ->
            map.values
                .sortedWith(compareByDescending<ChatThreadEntity> { it.isPinned }.thenByDescending { it.updatedAt })
                .map { entity ->
                    val msgs = messages.value[entity.id].orEmpty().sortedBy { it.sequenceOrder }
                    ChatThreadSummaryRow(
                        thread = entity,
                        messageCount = msgs.size,
                        lastMessagePreview = msgs.lastOrNull()?.content?.take(140),
                    )
                }
        }

    override fun searchThreadSummaries(query: String): Flow<List<ChatThreadSummaryRow>> =
        observeThreadSummaries().map { rows ->
            val q = query.lowercase()
            rows.filter { row ->
                row.thread.title
                    .lowercase()
                    .contains(q) ||
                    messages.value[row.thread.id].orEmpty().any { it.content.lowercase().contains(q) }
            }
        }

    override fun observeThread(threadId: String): Flow<ChatThreadEntity?> = threads.map { it[threadId] }

    override suspend fun getThreadById(threadId: String): ChatThreadEntity? = threads.value[threadId]

    override fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>> =
        messages.map { it[threadId].orEmpty().sortedWith(compareBy({ it.sequenceOrder }, { it.timestamp })) }

    override suspend fun getNextSequenceOrder(threadId: String): Int =
        (messages.value[threadId].orEmpty().maxOfOrNull { it.sequenceOrder } ?: -1) + 1

    override suspend fun insertThread(thread: ChatThreadEntity) {
        threads.update { it + (thread.id to thread) }
    }

    override suspend fun upsertMessage(message: ChatMessageEntity) {
        messages.update { map ->
            val updated = map[message.threadId].orEmpty().filterNot { it.id == message.id } + message
            map + (message.threadId to updated)
        }
    }

    override suspend fun updateThreadTitle(
        threadId: String,
        title: String,
        updatedAt: Long,
    ): Int {
        val current = threads.value[threadId] ?: return 0
        threads.update { it + (threadId to current.copy(title = title, updatedAt = updatedAt)) }
        return 1
    }

    override suspend fun updateThreadLanguage(
        threadId: String,
        language: String?,
        updatedAt: Long,
    ): Int {
        val current = threads.value[threadId] ?: return 0
        threads.update { it + (threadId to current.copy(language = language, updatedAt = updatedAt)) }
        return 1
    }

    override suspend fun updateThreadPinned(
        threadId: String,
        isPinned: Boolean,
    ): Int {
        val current = threads.value[threadId] ?: return 0
        threads.update { it + (threadId to current.copy(isPinned = isPinned)) }
        return 1
    }

    override suspend fun touchThread(
        threadId: String,
        updatedAt: Long,
    ): Int {
        val current = threads.value[threadId] ?: return 0
        threads.update { it + (threadId to current.copy(updatedAt = updatedAt)) }
        return 1
    }

    override suspend fun deleteThread(threadId: String): Int {
        val existed = threads.value.containsKey(threadId)
        threads.update { it - threadId }
        messages.update { it - threadId }
        return if (existed) 1 else 0
    }

    override suspend fun deleteUnpinnedThreads(): Int {
        val toRemove =
            threads.value.values
                .filterNot { it.isPinned }
                .map { it.id }
                .toSet()
        threads.update { it - toRemove }
        messages.update { it - toRemove }
        return toRemove.size
    }

    override suspend fun deleteAllThreads(): Int {
        val count = threads.value.size
        threads.value = emptyMap()
        messages.value = emptyMap()
        return count
    }

    override suspend fun pruneUnpinnedThreads(keepCount: Int): Int {
        val unpinned =
            threads.value.values
                .filterNot { it.isPinned }
                .sortedByDescending { it.updatedAt }
        if (unpinned.size <= keepCount) return 0
        val toRemove = unpinned.drop(keepCount).map { it.id }.toSet()
        threads.update { it - toRemove }
        messages.update { it - toRemove }
        return toRemove.size
    }
}
