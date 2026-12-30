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
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiProviderConfigScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(AiProviderConfigScreen::class, AppScope::class)
@Composable
fun AiProviderConfigPresenter(
    screen: AiProviderConfigScreen,
    navigator: Navigator,
    settingsRepository: SettingsRepository,
): AiProviderConfigState {
    val provider = remember(screen.providerName) { resolveChatProvider(screen.providerName) }
    val chatSettings by settingsRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val coroutineScope = rememberCoroutineScope()

    var availableModels by remember(provider) { mutableStateOf<List<AiModelInfo>>(emptyList()) }
    var isLoadingModels by remember(provider) { mutableStateOf(false) }
    var isValidatingKey by remember(provider) { mutableStateOf(false) }
    var accountInfo by remember(provider) { mutableStateOf<ProviderAccountInfo?>(null) }
    var errorMessage by remember(provider) { mutableStateOf<String?>(null) }
    var successMessage by remember(provider) { mutableStateOf<String?>(null) }

    fun loadModels() {
        val apiKey = chatSettings.apiKeyFor(provider)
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
        val apiKey = chatSettings.apiKeyFor(provider)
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

    fun activateProvider() {
        coroutineScope.launch {
            settingsRepository.setChatProvider(provider)
            if (chatSettings.customModel.isBlank() ||
                chatSettings.customModel == ChatSettings.DEFAULT_OPENROUTER_MODEL ||
                chatSettings.customModel == ChatSettings.DEFAULT_OPENCODE_MODEL
            ) {
                val defaultModel =
                    when (provider) {
                        ChatProvider.OPENCODE_BYOK -> ChatSettings.DEFAULT_OPENCODE_MODEL
                        ChatProvider.OPENROUTER_BYOK -> ChatSettings.DEFAULT_OPENROUTER_MODEL
                        else -> ""
                    }
                if (defaultModel.isNotEmpty()) {
                    settingsRepository.setChatCustomModel(defaultModel)
                }
            }
            errorMessage = null
            successMessage = "${provider.displayName()} is now your active AI provider."
        }
    }

    return AiProviderConfigState(
        provider = provider,
        chatSettings = chatSettings,
        availableModels = availableModels,
        isLoadingModels = isLoadingModels,
        isValidatingKey = isValidatingKey,
        accountInfo = accountInfo,
        errorMessage = errorMessage,
        successMessage = successMessage,
        eventSink = { event ->
            when (event) {
                AiProviderConfigEvent.NavigateBack -> {
                    navigator.pop()
                }

                AiProviderConfigEvent.OpenChat -> {
                    navigator.goTo(ChatScreen())
                }

                AiProviderConfigEvent.ActivateProvider -> {
                    activateProvider()
                }

                is AiProviderConfigEvent.SetApiKey -> {
                    errorMessage = null
                    coroutineScope.launch {
                        settingsRepository.setChatProviderApiKey(provider, event.apiKey)
                    }
                }

                is AiProviderConfigEvent.SetCustomModel -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomModel(event.model)
                    }
                }

                is AiProviderConfigEvent.SetCustomEndpoint -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomEndpoint(event.endpoint)
                    }
                }

                AiProviderConfigEvent.FetchModels -> {
                    loadModels()
                }

                is AiProviderConfigEvent.SelectModel -> {
                    coroutineScope.launch {
                        settingsRepository.setChatCustomModel(event.modelId)
                    }
                }

                AiProviderConfigEvent.TestConnection -> {
                    testConnection()
                }

                AiProviderConfigEvent.DismissFeedback -> {
                    errorMessage = null
                    successMessage = null
                }
            }
        },
    )
}
