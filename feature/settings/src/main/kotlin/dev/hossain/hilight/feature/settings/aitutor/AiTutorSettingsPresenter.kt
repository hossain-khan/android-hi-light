package dev.hossain.hilight.feature.settings.aitutor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.ChatRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiProviderConfigScreen
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(AiTutorSettingsScreen::class, AppScope::class)
@Composable
fun AiTutorSettingsPresenter(
    navigator: Navigator,
    settingsRepository: SettingsRepository,
    chatRepository: ChatRepository,
): AiTutorSettingsState {
    val chatSettings by settingsRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val threads by chatRepository.observeThreads().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var availableModels by remember { mutableStateOf<List<AiModelInfo>>(emptyList()) }
    var isLoadingModels by remember { mutableStateOf(false) }
    var isValidatingKey by remember { mutableStateOf(false) }
    var accountInfo by remember { mutableStateOf<ProviderAccountInfo?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    fun loadModels() {
        val apiKey = chatSettings.apiKey
        val provider = chatSettings.provider
        if (apiKey.isBlank()) {
            errorMessage = "Please enter an API key first"
            return
        }
        coroutineScope.launch {
            isLoadingModels = true
            errorMessage = null
            val modelsResult =
                settingsRepository.fetchAvailableModels(
                    provider = provider,
                    apiKey = apiKey,
                    endpointUrl = chatSettings.customEndpointUrl,
                )
            val keyResult = settingsRepository.validateKey(provider, apiKey)
            modelsResult.fold(
                onSuccess = { models ->
                    availableModels = models
                    errorMessage = null
                },
                onFailure = { error ->
                    errorMessage = error.message ?: "Failed to fetch models"
                },
            )
            keyResult.onSuccess { info ->
                accountInfo = info
            }
            isLoadingModels = false
        }
    }

    fun testConnection() {
        val provider = chatSettings.provider
        val apiKey = chatSettings.apiKey
        coroutineScope.launch {
            isValidatingKey = true
            errorMessage = null
            successMessage = null
            when (provider) {
                ChatProvider.CLOUDFLARE_DEMO -> {
                    successMessage = "Cloudflare Workers AI is ready to use!"
                }

                ChatProvider.OPENROUTER_BYOK, ChatProvider.OPENCODE_BYOK -> {
                    if (apiKey.isBlank()) {
                        errorMessage = "Please enter an API key to test connection"
                    } else {
                        val keyResult = settingsRepository.validateKey(provider, apiKey)
                        keyResult.fold(
                            onSuccess = { info ->
                                accountInfo = info
                                successMessage =
                                    if (info.creditRemaining != null) {
                                        "Connected successfully! Balance: $${info.creditRemaining}"
                                    } else {
                                        "Connected successfully to ${info.label ?: "account"}!"
                                    }
                                loadModels()
                            },
                            onFailure = { error ->
                                errorMessage = error.message ?: "Failed to validate key"
                            },
                        )
                    }
                }

                ChatProvider.CUSTOM -> {
                    if (chatSettings.customEndpointUrl.isBlank()) {
                        errorMessage = "Please specify an endpoint URL"
                    } else {
                        successMessage = "Custom endpoint configuration saved."
                    }
                }
            }
            isValidatingKey = false
        }
    }

    return AiTutorSettingsState(
        chatSettings = chatSettings,
        availableModels = availableModels,
        isLoadingModels = isLoadingModels,
        isValidatingKey = isValidatingKey,
        accountInfo = accountInfo,
        savedThreadCount = threads.size,
        unpinnedThreadCount = threads.count { !it.thread.isPinned },
        errorMessage = errorMessage,
        successMessage = successMessage,
        eventSink = { event ->
            when (event) {
                AiTutorSettingsEvent.NavigateBack -> {
                    navigator.pop()
                }

                AiTutorSettingsEvent.OpenChat -> {
                    navigator.goTo(ChatScreen())
                }

                is AiTutorSettingsEvent.OpenProviderConfig -> {
                    navigator.goTo(AiProviderConfigScreen(event.provider.name))
                }

                is AiTutorSettingsEvent.SetProvider -> {
                    availableModels = emptyList()
                    accountInfo = null
                    errorMessage = null
                    successMessage = null
                    coroutineScope.launch {
                        settingsRepository.setChatProvider(event.provider)
                        if (chatSettings.customModel.isBlank() ||
                            chatSettings.customModel == ChatSettings.DEFAULT_OPENROUTER_MODEL ||
                            chatSettings.customModel == ChatSettings.DEFAULT_OPENCODE_MODEL
                        ) {
                            val defaultModel =
                                when (event.provider) {
                                    ChatProvider.OPENCODE_BYOK -> ChatSettings.DEFAULT_OPENCODE_MODEL
                                    ChatProvider.OPENROUTER_BYOK -> ChatSettings.DEFAULT_OPENROUTER_MODEL
                                    else -> ""
                                }
                            if (defaultModel.isNotEmpty()) {
                                settingsRepository.setChatCustomModel(defaultModel)
                            }
                        }
                    }
                }

                is AiTutorSettingsEvent.SetApiKey -> {
                    errorMessage = null
                    coroutineScope.launch {
                        settingsRepository.setChatApiKey(event.apiKey)
                    }
                }

                is AiTutorSettingsEvent.SetCustomModel -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomModel(event.model)
                    }
                }

                is AiTutorSettingsEvent.SetCustomEndpoint -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomEndpoint(event.endpoint)
                    }
                }

                is AiTutorSettingsEvent.SetAutoTitleAndTagging -> {
                    coroutineScope.launch {
                        settingsRepository.setChatAutoTitleAndTagging(event.enabled)
                    }
                }

                AiTutorSettingsEvent.FetchModels -> {
                    loadModels()
                }

                is AiTutorSettingsEvent.SelectModel -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomModel(event.modelId)
                    }
                }

                AiTutorSettingsEvent.TestConnection -> {
                    testConnection()
                }

                AiTutorSettingsEvent.ClearUnpinnedHistory -> {
                    coroutineScope.launch {
                        chatRepository.deleteUnpinnedThreads()
                        errorMessage = null
                        successMessage = "Unpinned conversations cleared."
                    }
                }

                AiTutorSettingsEvent.ClearAllHistory -> {
                    coroutineScope.launch {
                        chatRepository.deleteAllThreads()
                        errorMessage = null
                        successMessage = "All chat history cleared."
                    }
                }

                AiTutorSettingsEvent.DismissFeedback -> {
                    errorMessage = null
                    successMessage = null
                }
            }
        },
    )
}
