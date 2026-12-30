package dev.hossain.hilight.feature.settings.aitutor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiProviderConfigScreen
import dev.zacsweers.metro.AppScope

@CircuitInject(AiProviderConfigScreen::class, AppScope::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiProviderConfigUi(
    state: AiProviderConfigState,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    var showModelPickerBottomSheet by rememberSaveable { mutableStateOf(false) }

    val bridgedEventSink: (AiTutorSettingsEvent) -> Unit = { event ->
        when (event) {
            is AiTutorSettingsEvent.SetApiKey -> state.eventSink(AiProviderConfigEvent.SetApiKey(event.apiKey))
            is AiTutorSettingsEvent.SetCustomModel -> state.eventSink(AiProviderConfigEvent.SetCustomModel(event.model))
            is AiTutorSettingsEvent.SetCustomEndpoint -> state.eventSink(AiProviderConfigEvent.SetCustomEndpoint(event.endpoint))
            AiTutorSettingsEvent.FetchModels -> state.eventSink(AiProviderConfigEvent.FetchModels)
            is AiTutorSettingsEvent.SelectModel -> state.eventSink(AiProviderConfigEvent.SelectModel(event.modelId))
            AiTutorSettingsEvent.TestConnection -> state.eventSink(AiProviderConfigEvent.TestConnection)
            AiTutorSettingsEvent.OpenChat -> state.eventSink(AiProviderConfigEvent.OpenChat)
            AiTutorSettingsEvent.NavigateBack -> state.eventSink(AiProviderConfigEvent.NavigateBack)
            AiTutorSettingsEvent.DismissFeedback -> state.eventSink(AiProviderConfigEvent.DismissFeedback)
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.provider.displayName(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(AiProviderConfigEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (state.isActiveProvider) {
                        Button(
                            onClick = { state.eventSink(AiProviderConfigEvent.OpenChat) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Start Chatting with Tutor")
                        }
                    } else {
                        val canActivate = state.provider.isConfigured(state.chatSettings)
                        Button(
                            onClick = { state.eventSink(AiProviderConfigEvent.ActivateProvider) },
                            enabled = canActivate,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Use ${state.provider.displayName()}")
                        }
                        if (!canActivate) {
                            Text(
                                text =
                                    when (state.provider) {
                                        ChatProvider.CUSTOM -> "Enter an endpoint URL above to activate this provider."
                                        else -> "Enter an API key above to activate this provider."
                                    },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProviderOverviewCard(
                provider = state.provider,
                isActive = state.isActiveProvider,
            )

            if (state.errorMessage != null) {
                FeedbackBanner(
                    message = state.errorMessage,
                    isError = true,
                    onDismiss = { state.eventSink(AiProviderConfigEvent.DismissFeedback) },
                )
            }
            if (state.successMessage != null) {
                FeedbackBanner(
                    message = state.successMessage,
                    isError = false,
                    onDismiss = { state.eventSink(AiProviderConfigEvent.DismissFeedback) },
                )
            }

            when (state.provider) {
                ChatProvider.CLOUDFLARE_DEMO -> {
                    CloudflareConfigCard(
                        onOpenChat = { state.eventSink(AiProviderConfigEvent.OpenChat) },
                    )
                }

                ChatProvider.OPENROUTER_BYOK -> {
                    ByokConfigCard(
                        providerName = "OpenRouter",
                        providerWebsite = "https://openrouter.ai/keys",
                        keyPlaceholder = "sk-or-v1-...",
                        keyPrefix = "sk-or-",
                        apiKey = state.chatSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK),
                        chatSettings = state.chatSettings,
                        availableModels = state.availableModels,
                        isLoadingModels = state.isLoadingModels,
                        isValidatingKey = state.isValidatingKey,
                        accountInfo = state.accountInfo,
                        defaultModel = ChatSettings.DEFAULT_OPENROUTER_MODEL,
                        popularModels =
                            listOf(
                                "thinkingmachines/inkling-small:free" to "Inkling-Small (Free)",
                                "anthropic/claude-sonnet-4-5" to "Claude Sonnet 4.5",
                                "deepseek/deepseek-r1" to "DeepSeek R1",
                                "qwen/qwen-2.5-72b-instruct" to "Qwen 2.5 72B",
                                "moonshotai/kimi-k2" to "Kimi K2",
                            ),
                        endpointPlaceholder = ChatSettings.DEFAULT_OPENROUTER_URL,
                        onOpenModelPicker = { showModelPickerBottomSheet = true },
                        eventSink = bridgedEventSink,
                        onOpenUrl = { uriHandler.openUri(it) },
                    )
                }

                ChatProvider.OPENCODE_BYOK -> {
                    ByokConfigCard(
                        providerName = "OpenCode",
                        providerWebsite = "https://opencode.ai",
                        keyPlaceholder = "opencode-...",
                        keyPrefix = "opencode-",
                        apiKey = state.chatSettings.apiKeyFor(ChatProvider.OPENCODE_BYOK),
                        chatSettings = state.chatSettings,
                        availableModels = state.availableModels,
                        isLoadingModels = state.isLoadingModels,
                        isValidatingKey = state.isValidatingKey,
                        accountInfo = state.accountInfo,
                        defaultModel = ChatSettings.DEFAULT_OPENCODE_MODEL,
                        popularModels =
                            listOf(
                                "moonshotai/kimi-k2" to "Kimi K2",
                                "deepseek/deepseek-r1" to "DeepSeek R1",
                                "qwen/qwen-2.5-72b-instruct" to "Qwen 2.5 72B",
                            ),
                        endpointPlaceholder = ChatSettings.DEFAULT_OPENCODE_URL,
                        onOpenModelPicker = { showModelPickerBottomSheet = true },
                        eventSink = bridgedEventSink,
                        onOpenUrl = { uriHandler.openUri(it) },
                    )
                }

                ChatProvider.CUSTOM -> {
                    CustomEndpointConfigCard(
                        apiKey = state.chatSettings.apiKeyFor(ChatProvider.CUSTOM),
                        chatSettings = state.chatSettings,
                        isValidating = state.isValidatingKey,
                        eventSink = bridgedEventSink,
                    )
                }
            }

            Text(
                text = "Changes are saved automatically on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showModelPickerBottomSheet) {
        ModelSelectionBottomSheet(
            provider = state.provider,
            models = state.availableModels,
            selectedModelId = state.chatSettings.customModel,
            onModelSelected = { modelId ->
                state.eventSink(AiProviderConfigEvent.SelectModel(modelId))
            },
            onDismiss = { showModelPickerBottomSheet = false },
        )
    }
}

@Composable
private fun ProviderOverviewCard(
    provider: ChatProvider,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val summary =
        when (provider) {
            ChatProvider.CLOUDFLARE_DEMO -> {
                "Built-in serverless demo with zero setup. Includes optional background auto-title and tag generation for saved chat snippets."
            }

            ChatProvider.OPENROUTER_BYOK -> {
                "Use a single OpenRouter API key to access 500+ models from Anthropic, OpenAI, Google, DeepSeek, Qwen, and more."
            }

            ChatProvider.OPENCODE_BYOK -> {
                "Connect your OpenCode API key to use curated code-focused models with fast streaming responses."
            }

            ChatProvider.CUSTOM -> {
                "Point Snippet at any OpenAI-compatible SSE streaming endpoint such as Ollama, LM Studio, vLLM, or your own proxy."
            }
        }
    val highlights =
        when (provider) {
            ChatProvider.CLOUDFLARE_DEMO -> listOf("FREE", "ZERO SETUP", "AUTO-TAGGING")
            ChatProvider.OPENROUTER_BYOK -> listOf("BYOK", "500+ MODELS")
            ChatProvider.OPENCODE_BYOK -> listOf("BYOK", "CODE-FOCUSED")
            ChatProvider.CUSTOM -> listOf("LOCAL", "SELF-HOSTED")
        }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Provider Overview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                highlights.forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun AiProviderConfigUiOpenRouterPreview() {
    HiLightTheme {
        AiProviderConfigUi(
            state =
                AiProviderConfigState(
                    provider = ChatProvider.OPENROUTER_BYOK,
                    chatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            apiKey = "sk-or-v1-sample-key",
                            customModel = ChatSettings.DEFAULT_OPENROUTER_MODEL,
                        ),
                    accountInfo =
                        ProviderAccountInfo(
                            isValid = true,
                            label = "Personal Key",
                            creditRemaining = 12.50,
                        ),
                ),
        )
    }
}
