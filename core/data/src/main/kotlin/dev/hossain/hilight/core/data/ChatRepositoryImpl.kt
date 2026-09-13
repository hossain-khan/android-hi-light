package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.network.ChatStreamingClient
import dev.hossain.hilight.core.network.model.ChatMessageDto
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.core.network.model.OpenRouterChatRequest
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Repository coordinating AI chat configuration and LLM response streaming.
 *
 * ### Architectural Responsibilities:
 * 1. **Data Layer Seam**: Sits in `:core:data` between persistent preferences ([ChatSettingsRepository])
 *    and remote network transport ([ChatStreamingClient]). Presenters consume this clean domain interface
 *    without coupling to OkHttp or low-level DTOs.
 * 2. **Provider Dispatching & Wire Protocol Mapping**:
 *    - Maps [ChatProvider] strategies ([ChatProvider.CLOUDFLARE_DEMO], [ChatProvider.OPENROUTER_BYOK],
 *      [ChatProvider.OPENCODE_BYOK], [ChatProvider.CUSTOM]) to their respective wire formats and endpoints.
 *    - Injects system prompts contextualized to the active programming language if specified.
 * 3. **Incremental Accumulation Flow**:
 *    - Consumes raw token chunks from the network stream and emits cumulative snapshot strings via [sendPrompt],
 *      allowing Compose UIs to display the progressively updating response with smooth streaming typography.
 * 4. **Thread Safety**: All streaming orchestrations are executed on [ioDispatcher].
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ChatRepositoryImpl(
    private val chatSettingsRepository: ChatSettingsRepository,
    private val chatStreamingClient: ChatStreamingClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChatRepository {
    override val chatSettings: Flow<ChatSettings> = chatSettingsRepository.settings

    override suspend fun updateChatSettings(settings: ChatSettings) {
        chatSettingsRepository.updateSettings(settings)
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

            val tokenFlow =
                when (currentSettings.provider) {
                    ChatProvider.CLOUDFLARE_DEMO -> {
                        val cfHistory = conversationHistory.map { it.toDto() }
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
                        val sysPrompt =
                            if (language != null) {
                                "You are an expert programming assistant. Answer programming questions concisely and provide idiomatic code examples in $language."
                            } else {
                                "You are an expert programming assistant. Answer programming questions concisely with clear code examples."
                            }
                        orMessages.add(ChatMessageDto(role = "system", content = sysPrompt))
                        orMessages.addAll(conversationHistory.map { it.toDto() })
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
                        val sysPrompt =
                            if (language != null) {
                                "You are an expert programming assistant. Answer programming questions concisely and provide idiomatic code examples in $language."
                            } else {
                                "You are an expert programming assistant. Answer programming questions concisely with clear code examples."
                            }
                        orMessages.add(ChatMessageDto(role = "system", content = sysPrompt))
                        orMessages.addAll(conversationHistory.map { it.toDto() })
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
                        val messages = conversationHistory.map { it.toDto() } + ChatMessageDto("user", prompt)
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

    private fun ChatMessage.toDto(): ChatMessageDto =
        ChatMessageDto(
            role =
                when (role) {
                    ChatRole.USER -> "user"
                    ChatRole.ASSISTANT -> "assistant"
                },
            content = content,
        )
}
