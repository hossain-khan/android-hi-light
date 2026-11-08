package dev.hossain.hilight.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.theme.HiLightThemeSet
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.highlight.ui.ThemePalettePreview
import dev.hossain.hilight.core.highlight.ui.contrastDarkColor
import dev.hossain.hilight.core.highlight.ui.contrastLightColor
import dev.hossain.hilight.core.highlight.ui.resolveThemeTextColor
import dev.hossain.hilight.core.model.AiModelInfo
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.zacsweers.metro.AppScope
import kotlin.math.roundToInt
import dev.hossain.hilight.core.designsystem.R as DesignR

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
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(SettingsEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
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
                    .ambientRadialScrim(color = MaterialTheme.colorScheme.primary)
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

            // AI Code Assistant (BYOK) Section
            AiTutorNavigationCard(
                chatSettings = state.chatSettings,
                onClick = { state.eventSink(SettingsEvent.OpenAiTutorSettings) },
            )

            // Code Execution (Playground) Section
            PlaygroundNavigationCard(
                playgroundSettings = state.playgroundSettings,
                onClick = { state.eventSink(SettingsEvent.OpenPlaygroundSettings) },
            )

            // GitHub Gists Section
            GitHubGistNavigationCard(
                authState = state.gitHubAuthState,
                onClick = { state.eventSink(SettingsEvent.OpenGists) },
            )

            // About Section
            AboutSection(
                appVersion = state.appVersion,
                onOpenShowcase = { state.eventSink(SettingsEvent.OpenShowcase) },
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
    val isDark =
        when (settings.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }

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

        // Live Code Preview Hero
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Live Code Preview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            CodeBlock(
                code = PREVIEW_CODE_SAMPLE,
                language = "kotlin",
                appearanceSettings = settings,
                prebuiltHighlight = prebuiltHighlightSeam,
                modifier = Modifier.fillMaxWidth(),
            )
        }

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

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val themeModes = ThemeMode.entries
                    themeModes.forEachIndexed { index, mode ->
                        val isSelected = settings.themeMode == mode
                        val (label, iconRes) =
                            when (mode) {
                                ThemeMode.SYSTEM -> "System" to DesignR.drawable.light_mode_auto_24dp
                                ThemeMode.LIGHT -> "Light" to DesignR.drawable.light_mode_24dp
                                ThemeMode.DARK -> "Dark" to DesignR.drawable.dark_mode_24dp
                            }
                        SegmentedButton(
                            shape =
                                SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = themeModes.size,
                                ),
                            onClick = { eventSink(SettingsEvent.SetThemeMode(mode)) },
                            selected = isSelected,
                            icon = {
                                Icon(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                                )
                            },
                            label = { Text(label) },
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
                    text = "Syntax Highlight Theme",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Paired syntax palette that adapts to light and dark modes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(12.dp))

                val selectedSet =
                    HiLightThemeRegistry.findThemeSetFor(
                        lightThemeId = settings.lightThemeId,
                        darkThemeId = settings.darkThemeId,
                    )

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HiLightThemeRegistry.themeSets.forEach { themeSet ->
                        val isSelected = selectedSet?.id == themeSet.id
                        ThemePaletteCard(
                            themeSet = themeSet,
                            isSelected = isSelected,
                            isDark = isDark,
                            onClick = {
                                eventSink(
                                    SettingsEvent.SetThemePair(
                                        lightThemeId = themeSet.lightThemeId,
                                        darkThemeId = themeSet.darkThemeId,
                                    ),
                                )
                            },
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
            }
        }
    }
}

private const val COMPOSE_HIGHLIGHT_GITHUB_URL = "https://github.com/hossain-khan/android-compose-highlight"
private const val COMPOSE_HIGHLIGHT_GITHUB_PAGES_DOCS_URL = "https://hossain-khan.github.io/android-compose-highlight/"
private const val COMPOSE_HIGHLIGHT_MAVEN_URL = "https://central.sonatype.com/artifact/dev.hossain/compose-highlight"
private const val APP_WEBSITE_URL = "https://liquidlabs.ca/android/snippet/"
private const val APP_PRIVACY_URL = "https://liquidlabs.ca/android/snippet/privacy.html"
private const val APP_TERMS_URL = "https://liquidlabs.ca/android/snippet/terms-of-service.html"

@Composable
private fun AboutSection(
    appVersion: String,
    onOpenShowcase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current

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
                    text = "Snippet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "A personal code notebook and official showcase application for dev.hossain:compose-highlight on Android.",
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

                Spacer(modifier = Modifier.height(12.dp))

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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Library Showcase",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "DEMO",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { uriHandler.openUri(COMPOSE_HIGHLIGHT_GITHUB_URL) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("GitHub", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { uriHandler.openUri(COMPOSE_HIGHLIGHT_GITHUB_PAGES_DOCS_URL) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Library Docs", style = MaterialTheme.typography.labelMedium)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    TextButton(onClick = { uriHandler.openUri(APP_WEBSITE_URL) }) {
                        Text("Website", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { uriHandler.openUri(APP_PRIVACY_URL) }) {
                        Text("Privacy", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { uriHandler.openUri(APP_TERMS_URL) }) {
                        Text("Terms", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTutorNavigationCard(
    chatSettings: ChatSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val (providerTitle, providerSubtitle) =
                        when (chatSettings.provider) {
                            ChatProvider.CLOUDFLARE_DEMO -> {
                                "Cloudflare Workers AI" to "Built-in • Gemma 2 • Zero configuration"
                            }

                            ChatProvider.OPENROUTER_BYOK -> {
                                val model = chatSettings.customModel.ifBlank { ChatSettings.DEFAULT_OPENROUTER_MODEL }
                                "OpenRouter (BYOK)" to model
                            }

                            ChatProvider.OPENCODE_BYOK -> {
                                val model = chatSettings.customModel.ifBlank { ChatSettings.DEFAULT_OPENCODE_MODEL }
                                "OpenCode (BYOK)" to model
                            }

                            ChatProvider.CUSTOM -> {
                                val model = chatSettings.customModel.ifBlank { "Custom endpoint" }
                                "Custom OpenAI API" to model
                            }
                        }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = providerTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color =
                                if (chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                        ) {
                            Text(
                                text = if (chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO) "FREE" else "BYOK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color =
                                    if (chatSettings.provider == ChatProvider.CLOUDFLARE_DEMO) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = providerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Configure AI Tutor",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun GitHubGistNavigationCard(
    authState: GitHubAuthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "GitHub Gists",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(DesignR.drawable.ic_github_gist_24dp),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val title: String
                    val subtitle: String
                    val badgeText: String
                    val badgeContainerColor =
                        if (authState.isAuthenticated) {
                            val user = authState.user
                            title = if (user != null) "@${user.login}" else "Connected"
                            subtitle = "Manage your gists and import/export snippets"
                            badgeText = "CONNECTED"
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            title = "GitHub Gists"
                            subtitle = "Connect Personal Access Token to sync gists"
                            badgeText = "CONNECT"
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        }

                    val badgeContentColor =
                        if (authState.isAuthenticated) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = badgeContainerColor,
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeContentColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Navigate to GitHub Gists",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaygroundNavigationCard(
    playgroundSettings: PlaygroundSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Code Execution",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val isEnabled = playgroundSettings.isEnabled
                    val title = "Code Playground"
                    val subtitle = "Run Kotlin, Rust, Go, Python, TypeScript, Java, and Swift snippets remotely"
                    val badgeText = if (isEnabled) "ENABLED" else "DISABLED"
                    val badgeContainerColor =
                        if (isEnabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                    val badgeContentColor =
                        if (isEnabled) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = badgeContainerColor,
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeContentColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Configure Code Execution",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * A selectable card tile for a [HiLightThemeSet] displaying a [ThemePalettePreview] on top
 * and the theme's name below.
 *
 * The card's container background is set to the theme's actual background color
 * for the currently active theme mode (light or dark).
 */
@Composable
private fun ThemePaletteCard(
    themeSet: HiLightThemeSet,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeThemeId = if (isDark) themeSet.darkThemeId else themeSet.lightThemeId
    val highlightTheme =
        remember(activeThemeId, isDark) {
            HiLightThemeRegistry.resolveOrDefault(activeThemeId, isDark)
        }

    val containerBg =
        highlightTheme.backgroundColor.takeIf { it != Color.Unspecified }
            ?: MaterialTheme.colorScheme.surfaceContainerHigh

    val unselectedTextColor =
        resolveThemeTextColor(
            theme = highlightTheme,
            containerBg = containerBg,
            fallbackDark = MaterialTheme.colorScheme.contrastLightColor(),
            fallbackLight = MaterialTheme.colorScheme.contrastDarkColor(),
        )

    val border =
        if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerBg,
        border = border,
        modifier =
            modifier
                .width(112.dp)
                .selectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = onClick,
                ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ThemePalettePreview(
                theme = highlightTheme,
                containerColor = containerBg,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = themeSet.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else unselectedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ThemePaletteCardPreview() {
    HiLightTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemePaletteCard(
                    themeSet = HiLightThemeRegistry.themeSets[0],
                    isSelected = true,
                    isDark = true,
                    onClick = {},
                )
                ThemePaletteCard(
                    themeSet = HiLightThemeRegistry.themeSets[1],
                    isSelected = false,
                    isDark = true,
                    onClick = {},
                )
            }
        }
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
                    appVersion = "0.9.0 (debug)",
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
                    appVersion = "0.9.0 (debug)",
                ),
        )
    }
}
