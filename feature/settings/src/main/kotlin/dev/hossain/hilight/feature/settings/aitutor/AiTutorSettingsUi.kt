package dev.hossain.hilight.feature.settings.aitutor

import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
    var showModelPickerBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showClearHistoryDialog by rememberSaveable { mutableStateOf(false) }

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
                    subtitle = "Built-in demo powered by Cloudflare Workers AI. Free to use with no configuration needed.",
                    badges = listOf("FREE", "ZERO SETUP"),
                    isSelected = state.chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.CLOUDFLARE_DEMO)) },
                )

                ProviderSelectionCard(
                    title = "OpenRouter",
                    subtitle = "Access hundreds of models from multiple providers with a single API key.",
                    badges = listOf("BYOK", "500+ MODELS"),
                    isSelected = state.chatSettings.provider == ChatProvider.OPENROUTER_BYOK,
                    onClick = { state.eventSink(AiTutorSettingsEvent.SetProvider(ChatProvider.OPENROUTER_BYOK)) },
                )

                ProviderSelectionCard(
                    title = "OpenCode",
                    subtitle = "Code-focused platform with a curated set of models. Bring your own API key.",
                    badges = listOf("BYOK"),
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

            Crossfade(
                targetState = state.chatSettings.provider,
                modifier = Modifier.animateContentSize(),
                label = "ProviderConfigCrossfade",
            ) { provider ->
                when (provider) {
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
                                    "anthropic/claude-sonnet-4-5" to "Claude Sonnet 4.5",
                                    "deepseek/deepseek-r1" to "DeepSeek R1",
                                    "qwen/qwen-2.5-72b-instruct" to "Qwen 2.5 72B",
                                    "moonshotai/kimi-k2" to "Kimi K2",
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
                                    "moonshotai/kimi-k2" to "Kimi K2",
                                    "deepseek/deepseek-r1" to "DeepSeek R1",
                                    "qwen/qwen-2.5-72b-instruct" to "Qwen 2.5 72B",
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

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )

            Text(
                text = "Saved Snippets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            AutoTitleAndTaggingCard(
                enabled = state.chatSettings.autoTitleAndTagging,
                isCloudflareProvider = state.chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO,
                onCheckedChange = { state.eventSink(AiTutorSettingsEvent.SetAutoTitleAndTagging(it)) },
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )

            Text(
                text = "Chat History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            ChatHistoryManagementCard(
                savedThreadCount = state.savedThreadCount,
                unpinnedThreadCount = state.unpinnedThreadCount,
                onClearHistoryClick = { showClearHistoryDialog = true },
            )
        }
    }

    if (showClearHistoryDialog) {
        val pinnedCount = (state.savedThreadCount - state.unpinnedThreadCount).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear Chat History?") },
            text = {
                val summary =
                    if (pinnedCount > 0) {
                        "You have ${state.savedThreadCount} saved conversations ($pinnedCount pinned). " +
                            "Clear only unpinned conversations or delete all history?"
                    } else {
                        "Delete all ${state.savedThreadCount} saved conversations and their messages? This cannot be undone."
                    }
                Text(summary)
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (pinnedCount > 0 && state.unpinnedThreadCount > 0) {
                        TextButton(
                            onClick = {
                                showClearHistoryDialog = false
                                state.eventSink(AiTutorSettingsEvent.ClearUnpinnedHistory)
                            },
                        ) {
                            Text("Clear Unpinned")
                        }
                    }
                    TextButton(
                        onClick = {
                            showClearHistoryDialog = false
                            state.eventSink(AiTutorSettingsEvent.ClearAllHistory)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text("Clear All")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel")
                }
            },
        )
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
private fun ChatHistoryManagementCard(
    savedThreadCount: Int,
    unpinnedThreadCount: Int,
    onClearHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinnedCount = (savedThreadCount - unpinnedThreadCount).coerceAtLeast(0)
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
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text =
                        when (savedThreadCount) {
                            0 -> "No saved conversations"
                            1 -> "1 saved conversation"
                            else -> "$savedThreadCount saved conversations"
                        },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        if (pinnedCount > 0) {
                            "$pinnedCount pinned • Stored locally in SQLite"
                        } else {
                            "Stored locally on your device"
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(
                onClick = onClearHistoryClick,
                enabled = savedThreadCount > 0,
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Clear")
            }
        }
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
                    text = "Configure AI Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        "Use the built-in Cloudflare demo with no setup, or connect your own API key (BYOK) " +
                            "to use models from OpenRouter, OpenCode, or a custom endpoint.",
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
private fun AutoTitleAndTaggingCard(
    enabled: Boolean,
    isCloudflareProvider: Boolean,
    onCheckedChange: (Boolean) -> Unit,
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
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Auto-title & tag saved snippets",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        if (isCloudflareProvider) {
                            "Automatically generates a descriptive title and topic tags in the background " +
                                "using Cloudflare Workers AI when saving code from AI Chat."
                        } else {
                            "Only runs when Cloudflare Workers AI is selected so your BYOK API tokens are never spent."
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onCheckedChange,
            )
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
