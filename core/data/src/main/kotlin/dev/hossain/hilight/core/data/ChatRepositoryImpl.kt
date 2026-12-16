package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.database.ChatDao
import dev.hossain.hilight.core.database.ChatMessageEntity
import dev.hossain.hilight.core.database.ChatThreadEntity
import dev.hossain.hilight.core.database.ChatThreadSummaryRow
import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.ChatThreadSummary
import dev.hossain.hilight.core.network.ChatStreamingClient
import dev.hossain.hilight.core.network.model.ChatMessageDto
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Repository coordinating AI chat configuration, persistent Room thread history, and LLM streaming.
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ChatRepositoryImpl(
    private val chatDao: ChatDao,
    private val chatSettingsRepository: ChatSettingsRepository,
    private val chatStreamingClient: ChatStreamingClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChatRepository {
    override val chatSettings: Flow<ChatSettings> = chatSettingsRepository.settings

    override suspend fun updateChatSettings(settings: ChatSettings) {
        chatSettingsRepository.updateSettings(settings)
    }

    override fun observeThreads(): Flow<List<ChatThreadSummary>> =
        chatDao.observeThreadSummaries().map { rows -> rows.map { it.toDomain() } }

    override fun searchThreads(query: String): Flow<List<ChatThreadSummary>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            observeThreads()
        } else {
            chatDao.searchThreadSummaries(trimmed).map { rows -> rows.map { it.toDomain() } }
        }
    }

    override fun observeThread(threadId: String): Flow<ChatThread?> = chatDao.observeThread(threadId).map { it?.toDomain() }

    override fun observeMessages(threadId: String): Flow<List<ChatMessage>> =
        chatDao.observeMessages(threadId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun createThread(
        title: String,
        language: String?,
    ): ChatThread =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            val entity =
                ChatThreadEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    language = language,
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now,
                )
            chatDao.insertThread(entity)
            chatDao.pruneUnpinnedThreads(ChatRepository.MAX_UNPINNED_THREADS)
            entity.toDomain()
        }

    override suspend fun saveMessage(
        threadId: String,
        message: ChatMessage,
    ) = withContext(ioDispatcher) {
        val nextOrder = chatDao.getNextSequenceOrder(threadId)
        val now = System.currentTimeMillis()
        chatDao.upsertMessage(
            ChatMessageEntity(
                id = message.id,
                threadId = threadId,
                role = message.role,
                content = message.content,
                timestamp = message.timestamp,
                sequenceOrder = nextOrder,
            ),
        )
        chatDao.touchThread(threadId, now)
        Unit
    }

    override suspend fun renameThread(
        threadId: String,
        title: String,
    ) = withContext(ioDispatcher) {
        val trimmed = title.trim()
        if (trimmed.isNotEmpty()) {
            chatDao.updateThreadTitle(threadId, trimmed, System.currentTimeMillis())
        }
    }

    override suspend fun updateThreadLanguage(
        threadId: String,
        language: String?,
    ) = withContext(ioDispatcher) {
        chatDao.updateThreadLanguage(threadId, language, System.currentTimeMillis())
        Unit
    }

    override suspend fun setThreadPinned(
        threadId: String,
        isPinned: Boolean,
    ) = withContext(ioDispatcher) {
        chatDao.updateThreadPinned(threadId, isPinned)
        if (!isPinned) {
            chatDao.pruneUnpinnedThreads(ChatRepository.MAX_UNPINNED_THREADS)
        }
        Unit
    }

    override suspend fun deleteThread(threadId: String) =
        withContext(ioDispatcher) {
            chatDao.deleteThread(threadId)
            Unit
        }

    override suspend fun deleteUnpinnedThreads() =
        withContext(ioDispatcher) {
            chatDao.deleteUnpinnedThreads()
            Unit
        }

    override suspend fun deleteAllThreads() =
        withContext(ioDispatcher) {
            chatDao.deleteAllThreads()
            Unit
        }

    override fun sendPrompt(
        prompt: String,
        language: String?,
        conversationHistory: List<ChatMessage>,
        sessionId: String?,
    ): Flow<String> =
        flow {
            val currentSettings = chatSettingsRepository.settings.first()
            val accumulated = StringBuilder()
            val windowedHistory = conversationHistory.takeLast(ChatRepository.MAX_CONTEXT_MESSAGES)

            val tokenFlow =
                when (currentSettings.provider) {
                    ChatProvider.CLOUDFLARE_DEMO -> {
                        val cfHistory = windowedHistory.map { it.toDto() }
                        val request =
                            CloudflareChatRequest(
                                prompt = prompt,
                                language = language,
                                conversationHistory = cfHistory,
                                sessionId = sessionId,
                            )
                        val url =
                            currentSettings.customEndpointUrl.ifBlank {
                                ChatStreamingClient.DEFAULT_CLOUDFLARE_URL
                            }
                        chatStreamingClient.streamCloudflareChat(request, url)
                    }

                    ChatProvider.OPENROUTER_BYOK -> {
                        val orMessages = mutableListOf<ChatMessageDto>()
                        val sysPrompt = buildSystemPrompt(language)
                        orMessages.add(ChatMessageDto(role = "system", content = sysPrompt))
                        orMessages.addAll(windowedHistory.map { it.toDto() })
                        orMessages.add(ChatMessageDto(role = "user", content = prompt))

                        val model =
                            currentSettings.customModel.ifBlank {
                                ChatSettings.DEFAULT_OPENROUTER_MODEL
                            }
                        val request =
                            OpenRouterChatRequest(
                                model = model,
                                stream = true,
                                messages = orMessages,
                            )
                        val endpoint =
                            currentSettings.customEndpointUrl.ifBlank {
                                ChatStreamingClient.DEFAULT_OPENROUTER_URL
                            }
                        chatStreamingClient.streamOpenRouterChat(request, currentSettings.apiKey, endpoint)
                    }

                    ChatProvider.OPENCODE_BYOK -> {
                        val orMessages = mutableListOf<ChatMessageDto>()
                        val sysPrompt = buildSystemPrompt(language)
                        orMessages.add(ChatMessageDto(role = "system", content = sysPrompt))
                        orMessages.addAll(windowedHistory.map { it.toDto() })
                        orMessages.add(ChatMessageDto(role = "user", content = prompt))

                        val model =
                            currentSettings.customModel.ifBlank {
                                ChatSettings.DEFAULT_OPENCODE_MODEL
                            }
                        val request =
                            OpenRouterChatRequest(
                                model = model,
                                stream = true,
                                messages = orMessages,
                            )
                        val endpoint =
                            currentSettings.customEndpointUrl.ifBlank {
                                ChatStreamingClient.DEFAULT_OPENCODE_URL
                            }
                        chatStreamingClient.streamOpenRouterChat(request, currentSettings.apiKey, endpoint)
                    }

                    ChatProvider.CUSTOM -> {
                        val messages = windowedHistory.map { it.toDto() } + ChatMessageDto("user", prompt)
                        val model = currentSettings.customModel.ifBlank { "default" }
                        val request =
                            OpenRouterChatRequest(
                                model = model,
                                stream = true,
                                messages = messages,
                            )
                        val endpoint =
                            currentSettings.customEndpointUrl.ifBlank {
                                ChatStreamingClient.DEFAULT_OPENROUTER_URL
                            }
                        chatStreamingClient.streamOpenRouterChat(request, currentSettings.apiKey, endpoint)
                    }
                }

            tokenFlow.collect { token ->
                accumulated.append(token)
                emit(accumulated.toString())
            }
        }.flowOn(ioDispatcher)

    private fun buildSystemPrompt(language: String?): String =
        if (language != null) {
            "You are an expert programming assistant. Answer programming questions concisely and provide idiomatic code examples in $language."
        } else {
            "You are an expert programming assistant. Answer programming questions concisely with clear code examples."
        }

    private fun ChatMessage.toDto(): ChatMessageDto =
        ChatMessageDto(
            role =
                when (role) {
                    ChatRole.USER -> "user"
                    ChatRole.ASSISTANT -> "assistant"
                },
            content = content,
        )

    private fun ChatThreadEntity.toDomain(): ChatThread =
        ChatThread(
            id = id,
            title = title,
            language = language,
            isPinned = isPinned,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    private fun ChatThreadSummaryRow.toDomain(): ChatThreadSummary =
        ChatThreadSummary(
            thread = thread.toDomain(),
            messageCount = messageCount,
            lastMessagePreview = lastMessagePreview,
        )

    private fun ChatMessageEntity.toDomain(): ChatMessage =
        ChatMessage(
            id = id,
            role = role,
            content = content,
            timestamp = timestamp,
            isStreaming = false,
        )
}
