package dev.hossain.hilight.feature.settings.aitutor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.zacsweers.metro.AppScope

@CircuitInject(AiTutorSettingsScreen::class, AppScope::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorSettingsUi(
    state: AiTutorSettingsState,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    var showModelPickerBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AI Coding Tutor",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(AiTutorSettingsEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Hero Intro Banner
            HeroIntroCard()

            // Feedback Banners (Error / Success)
            if (state.errorMessage != null) {
                FeedbackBanner(
                    message = state.errorMessage,
                    isError = true,
                    onDismiss = { state.eventSink(AiTutorSettingsEvent.DismissFeedback) },
                )
            }
            if (state.successMessage != null) {
                FeedbackBanner(
                    message = state.successMessage,
                    isError = false,
                    onDismiss = { state.eventSink(AiTutorSettingsEvent.DismissFeedback) },
                )
            }

            // Provider Selection Section
            Text(
                text = "Select Provider",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProviderSelectionCard(
                    title = "Cloudflare Workers AI",
                    subtitle = "Built-in serverless tutor hosted on Cloudflare edge. Completely free with zero configuration.",
                    badges = listOf("FREE", "ZERO SETUP", "ACTIVE READY"),
                    isSelected = state.chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.CLOUDFLARE_DEMO)) },
                )

                ProviderSelectionCard(
                    title = "OpenRouter (Recommended BYOK)",
                    subtitle = "Access Claude Fable 5, Claude Sonnet 5, DeepSeek V4 Pro, GPT-5.2, and 500+ models with one API key.",
                    badges = listOf("BYOK", "500+ MODELS"),
                    isSelected = state.chatSettings.provider == ChatProvider.OPENROUTER_BYOK,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.OPENROUTER_BYOK)) },
                )

                ProviderSelectionCard(
                    title = "OpenCode",
                    subtitle = "Curated code generation platform supporting Kimi K2.6, DeepSeek V4 Pro, and Qwen 3.7 Max.",
                    badges = listOf("BYOK", "DEV OPTIMIZED"),
                    isSelected = state.chatSettings.provider == ChatProvider.OPENCODE_BYOK,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.OPENCODE_BYOK)) },
                )

                ProviderSelectionCard(
                    title = "Custom OpenAI Endpoint",
                    subtitle = "Connect to local Ollama, LM Studio, vLLM, or self-hosted OpenAI-compatible proxy.",
                    badges = listOf("LOCAL", "SELF-HOSTED"),
                    isSelected = state.chatSettings.provider == ChatProvider.CUSTOM,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.CUSTOM)) },
                )
            }

            // Contextual Configuration for Selected Provider
            Text(
                text = "Configuration",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Box(modifier = Modifier.animateContentSize()) {
                when (state.chatSettings.provider) {
                    ChatProvider.CLOUDFLARE_DEMO -> {
                        CloudflareConfigCard(
                            onOpenChat = { state.eventSink(AiTutorSettingsEvent.OpenChat) },
                        )
                    }

                    ChatProvider.OPENROUTER_BYOK -> {
                        ByokConfigCard(
                            providerName = "OpenRouter",
                            providerWebsite = "https://openrouter.ai/keys",
                            keyPlaceholder = "sk-or-v1-...",
                            keyPrefix = "sk-or-",
                            chatSettings = state.chatSettings,
                            availableModels = state.availableModels,
                            isLoadingModels = state.isLoadingModels,
                            isValidatingKey = state.isValidatingKey,
                            accountInfo = state.accountInfo,
                            defaultModel = ChatSettings.DEFAULT_OPENROUTER_MODEL,
                            popularModels =
                                listOf(
                                    "thinkingmachines/inkling-small:free" to "Inkling-Small (Free)",
                                    "anthropic/claude-fable-5" to "Claude Fable 5 (#1)",
                                    "anthropic/claude-sonnet-5" to "Claude Sonnet 5",
                                    "deepseek/deepseek-v4-pro" to "DeepSeek V4 Pro",
                                    "google/gemini-3.1-pro-preview" to "Gemini 3.1 Pro",
                                    "openai/gpt-5.2" to "GPT-5.2",
                                    "qwen/qwen3.7-max" to "Qwen 3.7 Max",
                                    "moonshotai/kimi-k2.6" to "Kimi K2.6",
                                ),
                            endpointPlaceholder = ChatSettings.DEFAULT_OPENROUTER_URL,
                            onOpenModelPicker = { showModelPickerBottomSheet = true },
                            eventSink = state.eventSink,
                            onOpenUrl = { uriHandler.openUri(it) },
                        )
                    }

                    ChatProvider.OPENCODE_BYOK -> {
                        ByokConfigCard(
                            providerName = "OpenCode",
                            providerWebsite = "https://opencode.ai",
                            keyPlaceholder = "opencode-...",
                            keyPrefix = "opencode-",
                            chatSettings = state.chatSettings,
                            availableModels = state.availableModels,
                            isLoadingModels = state.isLoadingModels,
                            isValidatingKey = state.isValidatingKey,
                            accountInfo = state.accountInfo,
                            defaultModel = ChatSettings.DEFAULT_OPENCODE_MODEL,
                            popularModels =
                                listOf(
                                    "moonshotai/kimi-k2.6" to "Kimi K2.6",
                                    "deepseek-v4-pro" to "DeepSeek V4 Pro",
                                    "qwen3.7-max" to "Qwen 3.7 Max",
                                ),
                            endpointPlaceholder = ChatSettings.DEFAULT_OPENCODE_URL,
                            onOpenModelPicker = { showModelPickerBottomSheet = true },
                            eventSink = state.eventSink,
                            onOpenUrl = { uriHandler.openUri(it) },
                        )
                    }

                    ChatProvider.CUSTOM -> {
                        CustomEndpointConfigCard(
                            chatSettings = state.chatSettings,
                            isValidating = state.isValidatingKey,
                            eventSink = state.eventSink,
                        )
                    }
                }
            }

            // Auto-save confirmation
            Text(
                text = "✓ Settings are securely saved automatically on device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }

    if (showModelPickerBottomSheet) {
        ModelSelectionBottomSheet(
            provider = state.chatSettings.provider,
            models = state.availableModels,
            selectedModelId = state.chatSettings.customModel,
            onModelSelected = { modelId ->
                state.eventSink(AiTutorSettingsEvent.SelectModel(modelId))
            },
            onDismiss = { showModelPickerBottomSheet = false },
        )
    }
}

@Composable
private fun HeroIntroCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Power Your Code Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        "Use built-in Cloudflare AI out-of-the-box for free, or Bring Your Own Key (BYOK) " +
                            "to unlock frontier models like Claude Fable 5, DeepSeek V4 Pro, Gemini 3.1 Pro, and GPT-5.2.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
    val contentColor =
        if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isError) Icons.Default.Info else Icons.Default.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ProviderSelectionCard(
    title: String,
    subtitle: String,
    badges: List<String>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
            ),
        border =
            if (isSelected) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Radio-like selection dot
            Surface(
                shape = CircleShape,
                color =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                border =
                    if (isSelected) {
                        null
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                modifier = Modifier.size(20.dp),
            ) {
                if (isSelected) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudflareConfigCard(
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Cloudflare Workers AI Ready",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Gemma 2 coding tutor hosted serverless on Cloudflare edge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            Text(
                text =
                    "• Zero account registration or API keys needed\n" +
                        "• Fast edge-streamed responses with syntax highlighting\n" +
                        "• Interleaved explanations and runnable code snippets",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = onOpenChat,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Start Chatting with Tutor")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ByokConfigCard(
    providerName: String,
    providerWebsite: String,
    keyPlaceholder: String,
    keyPrefix: String,
    chatSettings: ChatSettings,
    availableModels: List<AiModelInfo>,
    isLoadingModels: Boolean,
    isValidatingKey: Boolean,
    accountInfo: ProviderAccountInfo?,
    defaultModel: String,
    popularModels: List<Pair<String, String>>,
    endpointPlaceholder: String,
    onOpenModelPicker: () -> Unit,
    eventSink: (AiTutorSettingsEvent) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showApiKey by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(chatSettings.customEndpointUrl.isNotBlank()) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header with Get API Key link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$providerName API Key",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = { onOpenUrl(providerWebsite) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("Get API Key ↗", style = MaterialTheme.typography.labelMedium)
                }
            }

            // API Key Input Field
            OutlinedTextField(
                value = chatSettings.apiKey,
                onValueChange = { eventSink(AiTutorSettingsEvent.SetApiKey(it.trim())) },
                label = { Text("$providerName API Key") },
                placeholder = { Text(keyPlaceholder) },
                singleLine = true,
                visualTransformation =
                    if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (chatSettings.apiKey.isNotEmpty()) {
                            IconButton(onClick = { eventSink(AiTutorSettingsEvent.SetApiKey("")) }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear API key")
                            }
                        }
                        TextButton(onClick = { showApiKey = !showApiKey }) {
                            Text(
                                text = if (showApiKey) "Hide" else "Show",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                },
                supportingText = {
                    Text("Stored encrypted on-device in DataStore")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // Account status badge if verified
            if (accountInfo != null) {
                ProviderAccountBadge(accountInfo = accountInfo)
            }

            // Model Selection
            Text(
                text = "Model Selection",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (availableModels.isNotEmpty()) {
                OutlinedCard(
                    onClick = onOpenModelPicker,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    colors =
                        CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Model: ${chatSettings.customModel.ifBlank { "None Selected" }}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${availableModels.size} models supported. Tap to browse catalog.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { eventSink(AiTutorSettingsEvent.FetchModels) },
                            enabled = !isLoadingModels,
                        ) {
                            if (isLoadingModels) {
                                CircularWavyProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh models",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { eventSink(AiTutorSettingsEvent.FetchModels) },
                    enabled = chatSettings.apiKey.isNotBlank() && !isLoadingModels,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoadingModels) {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fetching Available Models...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Discover Supported Models")
                    }
                }
            }

            // Custom Model Identifier
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = chatSettings.customModel,
                    onValueChange = { eventSink(AiTutorSettingsEvent.SetCustomModel(it.trim())) },
                    label = { Text("Model Identifier") },
                    placeholder = { Text(defaultModel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Quick popular models:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    popularModels.forEach { (modelId, displayName) ->
                        SuggestionChip(
                            onClick = {
                                eventSink(AiTutorSettingsEvent.SetCustomModel(modelId))
                            },
                            label = { Text(displayName) },
                        )
                    }
                }
            }

            // Advanced Options Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Advanced Options",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { showAdvanced = !showAdvanced }) {
                    Text(if (showAdvanced) "Hide" else "Show")
                }
            }

            AnimatedVisibility(visible = showAdvanced) {
                OutlinedTextField(
                    value = chatSettings.customEndpointUrl,
                    onValueChange = { eventSink(AiTutorSettingsEvent.SetCustomEndpoint(it.trim())) },
                    label = { Text("Endpoint URL Override (Optional)") },
                    placeholder = { Text(endpointPlaceholder) },
                    singleLine = true,
                    supportingText = {
                        Text("Leave blank to use official $providerName gateway")
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Test Connection Button
            Button(
                onClick = { eventSink(AiTutorSettingsEvent.TestConnection) },
                enabled = chatSettings.apiKey.isNotBlank() && !isValidatingKey,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
            ) {
                if (isValidatingKey) {
                    CircularWavyProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Validating Connection...")
                } else {
                    Text("Test Connection & Validate")
                }
            }
        }
    }
}

@Composable
private fun CustomEndpointConfigCard(
    chatSettings: ChatSettings,
    isValidating: Boolean,
    eventSink: (AiTutorSettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showApiKey by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Connect to Local or Self-Hosted LLMs",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "💡 Emulator Tip: Use http://10.0.2.2:11434/v1/chat/completions to access host machine Ollama / LM Studio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }

            OutlinedTextField(
                value = chatSettings.customEndpointUrl,
                onValueChange = { eventSink(AiTutorSettingsEvent.SetCustomEndpoint(it.trim())) },
                label = { Text("Endpoint URL") },
                placeholder = { Text("http://10.0.2.2:11434/v1/chat/completions") },
                singleLine = true,
                supportingText = {
                    Text("Full completions URL supporting SSE streaming")
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = chatSettings.customModel,
                onValueChange = { eventSink(AiTutorSettingsEvent.SetCustomModel(it.trim())) },
                label = { Text("Model Identifier") },
                placeholder = { Text("qwen3.7-max") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = chatSettings.apiKey,
                onValueChange = { eventSink(AiTutorSettingsEvent.SetApiKey(it.trim())) },
                label = { Text("API Key / Bearer Token (Optional)") },
                placeholder = { Text("Optional authorization token") },
                singleLine = true,
                visualTransformation =
                    if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showApiKey = !showApiKey }) {
                        Text(
                            text = if (showApiKey) "Hide" else "Show",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { eventSink(AiTutorSettingsEvent.TestConnection) },
                enabled = !isValidating,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save & Validate Endpoint")
            }
        }
    }
}

@Composable
private fun ProviderAccountBadge(
    accountInfo: ProviderAccountInfo,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = accountInfo.label ?: "Account Connected",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (accountInfo.creditRemaining != null) {
                    Text(
                        text = "Credit remaining: $${accountInfo.creditRemaining}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    )
                } else if (accountInfo.isFreeTier) {
                    Text(
                        text = "Free Tier Account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelSelectionBottomSheet(
    provider: ChatProvider,
    models: List<AiModelInfo>,
    selectedModelId: String,
    onModelSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var freeOnly by remember { mutableStateOf(false) }

    val hasFreeModels = remember(models) { models.any { it.isFree } }

    val filteredModels =
        remember(models, searchQuery, freeOnly) {
            models.filter { model ->
                val matchesSearch =
                    if (searchQuery.isBlank()) {
                        true
                    } else {
                        val query = searchQuery.trim()
                        model.name.contains(query, ignoreCase = true) ||
                            model.id.contains(query, ignoreCase = true) ||
                            (model.description?.contains(query, ignoreCase = true) == true)
                    }
                val matchesFree = if (freeOnly) model.isFree else true
                matchesSearch && matchesFree
            }
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text =
                            when (provider) {
                                ChatProvider.OPENROUTER_BYOK -> "Select OpenRouter Model"
                                ChatProvider.OPENCODE_BYOK -> "Select OpenCode Model"
                                else -> "Select Model"
                            },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${models.size} models supported on your account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name or id...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )

            if (hasFreeModels) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = !freeOnly,
                        onClick = { freeOnly = false },
                        label = { Text("All (${models.size})") },
                    )
                    FilterChip(
                        selected = freeOnly,
                        onClick = { freeOnly = true },
                        label = { Text("Free Only (${models.count { it.isFree }})") },
                    )
                }
            }

            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (filteredModels.isEmpty()) {
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matching models found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(filteredModels, key = { it.id }) { model ->
                        val isSelected = model.id == selectedModelId
                        OutlinedCard(
                            onClick = {
                                onModelSelected(model.id)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            border =
                                BorderStroke(
                                    1.dp,
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    },
                                ),
                            colors =
                                CardDefaults.outlinedCardColors(
                                    containerColor =
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                ),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = model.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (model.isFree) {
                                            Surface(
                                                shape = MaterialTheme.shapes.extraSmall,
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                            ) {
                                                Text(
                                                    text = "FREE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        val contextLength = model.contextLength
                                        if (contextLength != null && contextLength > 0) {
                                            val contextK = contextLength / 1024
                                            Surface(
                                                shape = MaterialTheme.shapes.extraSmall,
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            ) {
                                                Text(
                                                    text = "${contextK}k context",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = model.id,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                )

                                val description = model.description
                                if (!description.isNullOrBlank()) {
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun AiTutorSettingsUiCloudflarePreview() {
    HiLightTheme {
        AiTutorSettingsUi(
            state =
                AiTutorSettingsState(
                    chatSettings = ChatSettings.Default,
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun AiTutorSettingsUiByokPreview() {
    HiLightTheme {
        AiTutorSettingsUi(
            state =
                AiTutorSettingsState(
                    chatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            apiKey = "sk-or-v1-sample-api-key",
                            customModel = "anthropic/claude-3.5-sonnet",
                        ),
                    accountInfo =
                        ProviderAccountInfo(
                            isValid = true,
                            label = "Personal Account",
                            creditRemaining = 12.50,
                            isFreeTier = false,
                        ),
                ),
        )
    }
}
