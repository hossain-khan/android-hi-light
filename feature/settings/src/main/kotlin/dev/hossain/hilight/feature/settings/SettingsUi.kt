package dev.hossain.hilight.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.zacsweers.metro.AppScope
import kotlin.math.roundToInt

private const val PREVIEW_CODE_SAMPLE = """// Live syntax highlight preview
fun fibonacci(n: Int): Long {
    if (n <= 1) return n.toLong()
    return fibonacci(n - 1) + fibonacci(n - 2)
}"""

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(SettingsScreen::class, AppScope::class)
@Composable
fun SettingsUi(
    state: SettingsState,
    modifier: Modifier = Modifier,
) {
    SettingsContent(
        state = state,
        modifier = modifier,
        prebuiltHighlightSeam = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsState,
    modifier: Modifier = Modifier,
    prebuiltHighlightSeam: AnnotatedString? = null,
) {
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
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
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Appearance Section
            AppearanceSection(
                settings = state.settings,
                eventSink = state.eventSink,
                prebuiltHighlightSeam = prebuiltHighlightSeam,
            )

            // AI Coding Tutor (BYOK) Section
            AiTutorSection(
                chatSettings = state.chatSettings,
                availableModels = state.availableModels,
                isLoadingModels = state.isLoadingModels,
                accountInfo = state.accountInfo,
                modelsErrorMessage = state.modelsErrorMessage,
                eventSink = state.eventSink,
                onOpenUrl = { url -> uriHandler.openUri(url) },
            )

            // About Section
            AboutSection(
                appVersion = state.appVersion,
                onOpenShowcase = { state.eventSink(SettingsEvent.OpenShowcase) },
                onOpenUrl = { url -> uriHandler.openUri(url) },
            )
        }
    }
}

@Composable
private fun AppearanceSection(
    settings: AppearanceSettings,
    eventSink: (SettingsEvent) -> Unit,
    prebuiltHighlightSeam: AnnotatedString?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Appearance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        // Theme Mode Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Control whether the app follows system dark theme or is locked",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val isSelected = settings.themeMode == mode
                        FilterChip(
                            selected = isSelected,
                            onClick = { eventSink(SettingsEvent.SetThemeMode(mode)) },
                            label = {
                                Text(
                                    when (mode) {
                                        ThemeMode.SYSTEM -> "System"
                                        ThemeMode.LIGHT -> "Light"
                                        ThemeMode.DARK -> "Dark"
                                    },
                                )
                            },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                        )
                    }
                }
            }
        }

        // Code Themes Picker
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Syntax Highlight Themes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select active syntax palettes for light and dark themes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Light Theme",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HiLightThemeRegistry.lightThemes.forEach { descriptor ->
                        FilterChip(
                            selected = settings.lightThemeId == descriptor.id,
                            onClick = { eventSink(SettingsEvent.SetLightThemeId(descriptor.id)) },
                            label = { Text(descriptor.displayName) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Dark Theme",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HiLightThemeRegistry.darkThemes.forEach { descriptor ->
                        FilterChip(
                            selected = settings.darkThemeId == descriptor.id,
                            onClick = { eventSink(SettingsEvent.SetDarkThemeId(descriptor.id)) },
                            label = { Text(descriptor.displayName) },
                        )
                    }
                }
            }
        }

        // Font Size & Code Block Layout Options
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Font Size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Code Font Size",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Text size rendered inside code blocks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${settings.fontSize} sp",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                @Suppress("DEPRECATION")
                Slider(
                    value = settings.fontSize.toFloat(),
                    onValueChange = { eventSink(SettingsEvent.SetFontSize(it.roundToInt())) },
                    valueRange = 10f..22f,
                    steps = 5,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Show Line Numbers Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Line Numbers",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Display line numbering in code blocks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.showLineNumbers,
                        onCheckedChange = { eventSink(SettingsEvent.SetShowLineNumbers(it)) },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Soft Wrap Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Soft Wrap",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Wrap long code lines horizontally",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.softWrap,
                        onCheckedChange = { eventSink(SettingsEvent.SetSoftWrap(it)) },
                    )
                }
            }
        }

        // Live Preview
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Live Code Preview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            CodeBlock(
                code = PREVIEW_CODE_SAMPLE,
                language = "kotlin",
                appearanceSettings = settings,
                prebuiltHighlight = prebuiltHighlightSeam,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AboutSection(
    appVersion: String,
    onOpenShowcase: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "About",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "HiLight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "A personal code notebook for Android.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Version $appVersion",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Syntax highlighting powered by compose-highlight",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = { onOpenUrl("https://github.com/hossain-khan/android-compose-highlight") },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("GitHub", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = { onOpenUrl("https://central.sonatype.com/artifact/dev.hossain/compose-highlight") },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("Maven Central", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = { onOpenUrl("https://github.com/hossain-khan/android-hi-light") },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("HiLight Repo", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Showcase Library CTA Card
                OutlinedCard(
                    onClick = onOpenShowcase,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Showcase this library",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Explore syntax themes, language samples, and streaming demo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Navigate to compose-highlight showcase",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTutorSection(
    chatSettings: ChatSettings,
    availableModels: List<AiModelInfo>,
    isLoadingModels: Boolean,
    accountInfo: ProviderAccountInfo?,
    modelsErrorMessage: String?,
    eventSink: (SettingsEvent) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showApiKey by remember { mutableStateOf(false) }
    var showModelPickerBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "AI Coding Tutor (BYOK)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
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
                // Provider Selection
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Provider",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text =
                            "Choose between free built-in Cloudflare AI, Bring Your Own Key " +
                                "(BYOK) providers, or a custom OpenAI-compatible endpoint.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChatProvider.entries.forEach { provider ->
                            val isSelected = chatSettings.provider == provider
                            FilterChip(
                                selected = isSelected,
                                onClick = { eventSink(SettingsEvent.SetChatProvider(provider)) },
                                label = {
                                    Text(
                                        when (provider) {
                                            ChatProvider.CLOUDFLARE_DEMO -> "Cloudflare (Free)"
                                            ChatProvider.OPENROUTER_BYOK -> "OpenRouter"
                                            ChatProvider.OPENCODE_BYOK -> "OpenCode"
                                            ChatProvider.CUSTOM -> "Custom"
                                        },
                                    )
                                },
                                colors =
                                    FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                            )
                        }
                    }
                }

                // Provider specific content
                when (chatSettings.provider) {
                    ChatProvider.CLOUDFLARE_DEMO -> {
                        CloudflareProviderContent()
                    }

                    ChatProvider.OPENROUTER_BYOK -> {
                        OpenRouterProviderContent(
                            chatSettings = chatSettings,
                            availableModels = availableModels,
                            isLoadingModels = isLoadingModels,
                            accountInfo = accountInfo,
                            modelsErrorMessage = modelsErrorMessage,
                            showApiKey = showApiKey,
                            onToggleShowApiKey = { showApiKey = !showApiKey },
                            onOpenModelPicker = { showModelPickerBottomSheet = true },
                            eventSink = eventSink,
                            onOpenUrl = onOpenUrl,
                        )
                    }

                    ChatProvider.OPENCODE_BYOK -> {
                        OpenCodeProviderContent(
                            chatSettings = chatSettings,
                            availableModels = availableModels,
                            isLoadingModels = isLoadingModels,
                            accountInfo = accountInfo,
                            modelsErrorMessage = modelsErrorMessage,
                            showApiKey = showApiKey,
                            onToggleShowApiKey = { showApiKey = !showApiKey },
                            onOpenModelPicker = { showModelPickerBottomSheet = true },
                            eventSink = eventSink,
                            onOpenUrl = onOpenUrl,
                        )
                    }

                    ChatProvider.CUSTOM -> {
                        CustomEndpointProviderContent(
                            chatSettings = chatSettings,
                            showApiKey = showApiKey,
                            onToggleShowApiKey = { showApiKey = !showApiKey },
                            eventSink = eventSink,
                        )
                    }
                }
            }
        }
    }

    if (showModelPickerBottomSheet) {
        ModelSelectionBottomSheet(
            provider = chatSettings.provider,
            models = availableModels,
            selectedModelId = chatSettings.customModel,
            onModelSelected = { modelId ->
                eventSink(SettingsEvent.SelectModel(modelId))
            },
            onDismiss = { showModelPickerBottomSheet = false },
        )
    }
}

@Composable
private fun CloudflareProviderContent(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Cloudflare AI Tutor",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Zero Setup",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text =
                    "Specialized coding tutor hosted serverless on Cloudflare Workers. " +
                        "Completely free to use with no account or API key required.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OpenRouterProviderContent(
    chatSettings: ChatSettings,
    availableModels: List<AiModelInfo>,
    isLoadingModels: Boolean,
    accountInfo: ProviderAccountInfo?,
    modelsErrorMessage: String?,
    showApiKey: Boolean,
    onToggleShowApiKey: () -> Unit,
    onOpenModelPicker: () -> Unit,
    eventSink: (SettingsEvent) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "OpenRouter (openrouter.ai)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
                onClick = { onOpenUrl("https://openrouter.ai/keys") },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text("Get API Key ↗", style = MaterialTheme.typography.labelMedium)
            }
        }

        OutlinedTextField(
            value = chatSettings.apiKey,
            onValueChange = { eventSink(SettingsEvent.SetChatApiKey(it.trim())) },
            label = { Text("OpenRouter API Key") },
            placeholder = { Text("sk-or-v1-...") },
            singleLine = true,
            visualTransformation =
                if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = onToggleShowApiKey) {
                    Text(
                        text = if (showApiKey) "Hide" else "Show",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            },
            supportingText = {
                Text("Stored securely on device in DataStore")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (accountInfo != null) {
            ProviderAccountBadge(accountInfo = accountInfo)
        }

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
                            text = "${availableModels.size} models supported. Tap to browse.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { eventSink(SettingsEvent.FetchModels) },
                        enabled = !isLoadingModels,
                    ) {
                        if (isLoadingModels) {
                            CircularWavyProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh models",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        } else {
            OutlinedButton(
                onClick = { eventSink(SettingsEvent.FetchModels) },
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

        if (modelsErrorMessage != null) {
            Text(
                text = modelsErrorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = chatSettings.customModel,
                onValueChange = { eventSink(SettingsEvent.SetChatCustomModel(it.trim())) },
                label = { Text("Model Identifier") },
                placeholder = { Text(ChatSettings.DEFAULT_OPENROUTER_MODEL) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Suggested models:",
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
                val suggestions =
                    if (availableModels.isNotEmpty()) {
                        val freeModels = availableModels.filter { it.isFree }.take(3)
                        val otherModels = availableModels.filter { !it.isFree }.take(3)
                        (freeModels + otherModels).take(4)
                    } else {
                        emptyList()
                    }

                if (suggestions.isNotEmpty()) {
                    suggestions.forEach { model ->
                        SuggestionChip(
                            onClick = {
                                eventSink(SettingsEvent.SetChatCustomModel(model.id))
                            },
                            label = {
                                Text(if (model.isFree) "${model.name} (Free)" else model.name)
                            },
                        )
                    }
                } else {
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("meta-llama/llama-3.1-8b-instruct:free"))
                        },
                        label = { Text("Llama 3.1 8B (Free)") },
                    )
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("anthropic/claude-3.5-sonnet"))
                        },
                        label = { Text("Claude 3.5 Sonnet") },
                    )
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("deepseek/deepseek-chat"))
                        },
                        label = { Text("DeepSeek V3") },
                    )
                }
            }
        }

        OutlinedTextField(
            value = chatSettings.customEndpointUrl,
            onValueChange = { eventSink(SettingsEvent.SetChatCustomEndpoint(it.trim())) },
            label = { Text("Endpoint URL (Optional override)") },
            placeholder = { Text(ChatSettings.DEFAULT_OPENROUTER_URL) },
            singleLine = true,
            supportingText = {
                Text("Leave blank to use default OpenRouter endpoint")
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OpenCodeProviderContent(
    chatSettings: ChatSettings,
    availableModels: List<AiModelInfo>,
    isLoadingModels: Boolean,
    accountInfo: ProviderAccountInfo?,
    modelsErrorMessage: String?,
    showApiKey: Boolean,
    onToggleShowApiKey: () -> Unit,
    onOpenModelPicker: () -> Unit,
    eventSink: (SettingsEvent) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "OpenCode (opencode.ai)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
                onClick = { onOpenUrl("https://opencode.ai") },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text("Get API Key ↗", style = MaterialTheme.typography.labelMedium)
            }
        }

        OutlinedTextField(
            value = chatSettings.apiKey,
            onValueChange = { eventSink(SettingsEvent.SetChatApiKey(it.trim())) },
            label = { Text("OpenCode API Key") },
            placeholder = { Text("opencode-...") },
            singleLine = true,
            visualTransformation =
                if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = onToggleShowApiKey) {
                    Text(
                        text = if (showApiKey) "Hide" else "Show",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            },
            supportingText = {
                Text("Stored securely on device in DataStore")
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (accountInfo != null) {
            ProviderAccountBadge(accountInfo = accountInfo)
        }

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
                            text = "${availableModels.size} models supported on your plan. Tap to browse.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { eventSink(SettingsEvent.FetchModels) },
                        enabled = !isLoadingModels,
                    ) {
                        if (isLoadingModels) {
                            CircularWavyProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh models",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        } else {
            OutlinedButton(
                onClick = { eventSink(SettingsEvent.FetchModels) },
                enabled = chatSettings.apiKey.isNotBlank() && !isLoadingModels,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isLoadingModels) {
                    CircularWavyProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Fetching Plan Models...")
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

        if (modelsErrorMessage != null) {
            Text(
                text = modelsErrorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = chatSettings.customModel,
                onValueChange = { eventSink(SettingsEvent.SetChatCustomModel(it.trim())) },
                label = { Text("Model Identifier") },
                placeholder = { Text(ChatSettings.DEFAULT_OPENCODE_MODEL) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Suggested models:",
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
                val suggestions =
                    if (availableModels.isNotEmpty()) {
                        availableModels.take(4)
                    } else {
                        emptyList()
                    }

                if (suggestions.isNotEmpty()) {
                    suggestions.forEach { model ->
                        SuggestionChip(
                            onClick = {
                                eventSink(SettingsEvent.SetChatCustomModel(model.id))
                            },
                            label = { Text(model.name) },
                        )
                    }
                } else {
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("kimi-k3"))
                        },
                        label = { Text("Kimi K3") },
                    )
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("deepseek-v4-pro"))
                        },
                        label = { Text("DeepSeek V4 Pro") },
                    )
                    SuggestionChip(
                        onClick = {
                            eventSink(SettingsEvent.SetChatCustomModel("qwen3.8-max"))
                        },
                        label = { Text("Qwen 3.8 Max") },
                    )
                }
            }
        }

        OutlinedTextField(
            value = chatSettings.customEndpointUrl,
            onValueChange = { eventSink(SettingsEvent.SetChatCustomEndpoint(it.trim())) },
            label = { Text("Endpoint URL (Optional override)") },
            placeholder = { Text(ChatSettings.DEFAULT_OPENCODE_URL) },
            singleLine = true,
            supportingText = {
                Text("Leave blank to use default OpenCode endpoint")
            },
            modifier = Modifier.fillMaxWidth(),
        )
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

@Composable
private fun CustomEndpointProviderContent(
    chatSettings: ChatSettings,
    showApiKey: Boolean,
    onToggleShowApiKey: () -> Unit,
    eventSink: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Custom OpenAI-Compatible API",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
            value = chatSettings.customEndpointUrl,
            onValueChange = { eventSink(SettingsEvent.SetChatCustomEndpoint(it.trim())) },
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
            onValueChange = { eventSink(SettingsEvent.SetChatCustomModel(it.trim())) },
            label = { Text("Model Identifier") },
            placeholder = { Text("codellama") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = chatSettings.apiKey,
            onValueChange = { eventSink(SettingsEvent.SetChatApiKey(it.trim())) },
            label = { Text("API Key (Optional)") },
            placeholder = { Text("Optional authorization bearer token") },
            singleLine = true,
            visualTransformation =
                if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = onToggleShowApiKey) {
                    Text(
                        text = if (showApiKey) "Hide" else "Show",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun SettingsUiPreview() {
    HiLightTheme {
        SettingsContent(
            state =
                SettingsState(
                    settings = AppearanceSettings.Default,
                    chatSettings = ChatSettings.Default,
                    appVersion = "0.1.0",
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun SettingsUiByokPreview() {
    HiLightTheme {
        SettingsContent(
            state =
                SettingsState(
                    settings = AppearanceSettings.Default,
                    chatSettings =
                        ChatSettings(
                            provider = ChatProvider.OPENROUTER_BYOK,
                            apiKey = "sk-or-v1-sample-api-key",
                            customModel = ChatSettings.DEFAULT_OPENROUTER_MODEL,
                        ),
                    appVersion = "0.1.0",
                ),
        )
    }
}
