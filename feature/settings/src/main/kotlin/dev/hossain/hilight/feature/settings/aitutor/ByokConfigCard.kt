package dev.hossain.hilight.feature.settings.aitutor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ByokConfigCard(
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
    apiKey: String = chatSettings.apiKey,
) {
    var showApiKey by remember(providerName) { mutableStateOf(false) }
    var showAdvanced by remember(providerName) { mutableStateOf(chatSettings.customEndpointUrl.isNotBlank()) }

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
                    text = "API Key",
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
            ApiKeySecureTextField(
                apiKey = apiKey,
                onApiKeyChange = { eventSink(AiTutorSettingsEvent.SetApiKey(it)) },
                label = "$providerName API Key",
                placeholder = keyPlaceholder,
                showApiKey = showApiKey,
                onToggleShowApiKey = { showApiKey = !showApiKey },
                showClearButton = true,
                supportingText = "Encrypted and stored locally on this device",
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
                    enabled = apiKey.isNotBlank() && !isLoadingModels,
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
                if (apiKey.isBlank()) {
                    Text(
                        text = "Enter an API key above to browse available models.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
                enabled = apiKey.isNotBlank() && !isValidatingKey,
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
internal fun CustomEndpointConfigCard(
    chatSettings: ChatSettings,
    isValidating: Boolean,
    eventSink: (AiTutorSettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    apiKey: String = chatSettings.apiKey,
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

            ApiKeySecureTextField(
                apiKey = apiKey,
                onApiKeyChange = { eventSink(AiTutorSettingsEvent.SetApiKey(it)) },
                label = "API Key / Bearer Token (Optional)",
                placeholder = "Optional authorization token",
                showApiKey = showApiKey,
                onToggleShowApiKey = { showApiKey = !showApiKey },
                showClearButton = false,
                supportingText = null,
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
internal fun ProviderAccountBadge(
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

@Composable
private fun ApiKeySecureTextField(
    apiKey: String,
    onApiKeyChange: (String) -> Unit,
    label: String,
    placeholder: String,
    showApiKey: Boolean,
    onToggleShowApiKey: () -> Unit,
    showClearButton: Boolean,
    supportingText: String?,
    modifier: Modifier = Modifier,
) {
    val fieldState = rememberTextFieldState(initialText = apiKey)
    LaunchedEffect(apiKey) {
        if (fieldState.text.toString().trim() != apiKey) {
            fieldState.setTextAndPlaceCursorAtEnd(apiKey)
        }
    }
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString().trim() }.collect { trimmed ->
            if (trimmed != apiKey) {
                onApiKeyChange(trimmed)
            }
        }
    }

    OutlinedSecureTextField(
        state = fieldState,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        textObfuscationMode =
            if (showApiKey) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.RevealLastTyped
            },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp),
            ) {
                if (showClearButton && fieldState.text.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            fieldState.clearText()
                            onApiKeyChange("")
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear API key",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                TextButton(
                    onClick = onToggleShowApiKey,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (showApiKey) "Hide" else "Show",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        },
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier,
    )
}
