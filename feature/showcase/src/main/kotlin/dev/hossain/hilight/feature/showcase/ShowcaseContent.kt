package dev.hossain.hilight.feature.showcase

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.highlight.ui.StreamingCodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.feature.showcase.model.ShowcaseSample
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import dev.zacsweers.metro.AppScope
import dev.hossain.hilight.core.designsystem.R as DesignR

private const val GITHUB_URL = "https://github.com/hossain-khan/android-compose-highlight"
private const val LIBRARY_DOCS_URL = "https://hossain-khan.github.io/android-compose-highlight/"
private const val LIBRARY_VERSION = "0.37.0"

@CircuitInject(ShowcaseScreen::class, AppScope::class)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShowcaseContent(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(state.userMessage) {
        val message = state.userMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            state.eventSink(ShowcaseEvent.DismissMessage)
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection).testTag("showcase-screen"),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Showcase",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { state.eventSink(ShowcaseEvent.NavigateUp) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Navigate back",
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(true)) },
                                modifier = Modifier.testTag("showcase-api-recipes-action"),
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.code_24dp),
                                    contentDescription = "API Recipes",
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                    )
                    PrimaryTabRow(
                        selectedTabIndex = state.selectedSection.ordinal,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ShowcaseSection.entries.forEach { section ->
                            Tab(
                                selected = state.selectedSection == section,
                                onClick = { state.eventSink(ShowcaseEvent.SelectSection(section)) },
                                text = {
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (state.selectedSection == section) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val sectionGlow =
            when (state.selectedSection) {
                ShowcaseSection.THEMES -> MaterialTheme.colorScheme.primary
                ShowcaseSection.LANGUAGES -> MaterialTheme.colorScheme.secondary
                ShowcaseSection.STREAMING -> MaterialTheme.colorScheme.tertiary
            }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .ambientRadialScrim(color = sectionGlow),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Hero Card crediting compose-highlight
                    ShowcaseHeroCard(
                        onOpenGitHub = { uriHandler.openUri(GITHUB_URL) },
                        onOpenLibDocs = { uriHandler.openUri(LIBRARY_DOCS_URL) },
                        onOpenApiRecipes = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(true)) },
                    )

                    // Active Tab Content with directional animated transition
                    AnimatedContent(
                        targetState = state.selectedSection,
                        transitionSpec = {
                            if (targetState.ordinal > initialState.ordinal) {
                                (slideInHorizontally { width -> width / 3 } + fadeIn(animationSpec = tween(220)))
                                    .togetherWith(slideOutHorizontally { width -> -width / 3 } + fadeOut(animationSpec = tween(180)))
                            } else {
                                (slideInHorizontally { width -> -width / 3 } + fadeIn(animationSpec = tween(220)))
                                    .togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut(animationSpec = tween(180)))
                            }.using(SizeTransform(clip = false))
                        },
                        label = "ShowcaseSectionAnimation",
                    ) { section ->
                        when (section) {
                            ShowcaseSection.THEMES -> {
                                ThemeGallerySection(
                                    state = state,
                                )
                            }

                            ShowcaseSection.LANGUAGES -> {
                                LanguageMatrixSection(
                                    state = state,
                                )
                            }

                            ShowcaseSection.STREAMING -> {
                                StreamingReplaySection(
                                    state = state,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (state.isApiRecipesSheetVisible) {
        ShowcaseApiRecipesSheet(
            state = state,
            onDismiss = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(false)) },
        )
    }
}

@Composable
private fun ShowcaseHeroCard(
    onOpenGitHub: () -> Unit,
    onOpenLibDocs: () -> Unit,
    onOpenApiRecipes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        val primaryGlow = MaterialTheme.colorScheme.primary
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .ambientRadialScrim(color = primaryGlow, alpha = 0.08f),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "dev.hossain:compose-highlight",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "v$LIBRARY_VERSION",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = "Syntax Highlighting for Jetpack Compose",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text =
                        "High-performance, fully offline syntax highlighting powered by Highlight.js " +
                            "with native Compose AnnotatedString rendering. Explore bundled themes, 190+ " +
                            "languages, and streaming demo below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Feature highlight badges row
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HeroFeatureBadge(label = "Highlight.js Core")
                    HeroFeatureBadge(label = "190+ Languages")
                    HeroFeatureBadge(label = "8 Bundled Themes")
                    HeroFeatureBadge(label = "100% Offline")
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onOpenApiRecipes,
                        modifier = Modifier.weight(1.1f),
                    ) {
                        Icon(
                            painter = painterResource(DesignR.drawable.code_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("API Recipes", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenGitHub,
                        modifier = Modifier.weight(0.9f),
                    ) {
                        Icon(
                            painter = painterResource(DesignR.drawable.ic_github_gist_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GitHub", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenLibDocs,
                        modifier = Modifier.weight(0.9f),
                    ) {
                        Icon(
                            painter = painterResource(DesignR.drawable.book_ribbon_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Docs", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFeatureBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun ThemeGallerySection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Bundled Theme Palette",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Theme Selector Chips
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.availableThemes.forEach { theme ->
                val isSelected = theme.id == state.selectedThemeId
                FilterChip(
                    selected = isSelected,
                    onClick = { state.eventSink(ShowcaseEvent.SelectTheme(theme.id)) },
                    leadingIcon = {
                        Icon(
                            painter =
                                painterResource(
                                    if (theme.isDark) {
                                        DesignR.drawable.dark_mode_24dp
                                    } else {
                                        DesignR.drawable.light_mode_24dp
                                    },
                                ),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                    label = {
                        Text(
                            text = theme.displayName,
                            style = MaterialTheme.typography.labelMedium,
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

        // Live CodeBlock with selected theme
        CodeBlock(
            code = state.selectedSample.code,
            language = state.selectedSample.language,
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
            onHighlightComplete = {
                state.eventSink(ShowcaseEvent.RecordHighlightMetrics(it.timings.total.inWholeMilliseconds))
            },
        )

        // Action Buttons Row
        SampleActionsBar(
            sample = state.selectedSample,
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = state.selectedSample.code,
                        language = state.selectedSample.language,
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(ShowcaseEvent.SaveToNotebook(state.selectedSample))
            },
        )
    }
}

@Composable
private fun LanguageMatrixSection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Language Explorer",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Language Filter Chips
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.availableSamples.forEach { sample ->
                val isSelected = sample.id == state.selectedSample.id
                FilterChip(
                    selected = isSelected,
                    onClick = { state.eventSink(ShowcaseEvent.SelectSample(sample.id)) },
                    label = {
                        Text(
                            text = sample.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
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

        // Sample Description Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = state.selectedSample.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = state.selectedSample.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Live CodeBlock
        CodeBlock(
            code = state.selectedSample.code,
            language = state.selectedSample.language,
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
            onHighlightComplete = {
                state.eventSink(ShowcaseEvent.RecordHighlightMetrics(it.timings.total.inWholeMilliseconds))
            },
        )

        // Metrics Card
        MetricsSummaryCard(
            parseDurationMs = state.parseDurationMs,
            lineCount =
                state.selectedSample.code
                    .lines()
                    .size,
            charCount = state.selectedSample.code.length,
        )

        // Action Buttons Row
        SampleActionsBar(
            sample = state.selectedSample,
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = state.selectedSample.code,
                        language = state.selectedSample.language,
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(ShowcaseEvent.SaveToNotebook(state.selectedSample))
            },
        )
    }
}

@Composable
private fun StreamingReplaySection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    val fullTargetCode = remember { ShowcaseSamples.streamingSample }
    val progressFraction =
        if (fullTargetCode.isEmpty()) 0f else (state.streamingCode.length.toFloat() / fullTargetCode.length).coerceIn(0f, 1f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Streaming Syntax Highlighting",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Explanatory Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Live Token-by-Token Streaming",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        "Demonstrates StreamingSyntaxHighlightedCode debouncing tokens " +
                            "as they stream in from an LLM response or network stream.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Streaming Controls Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { state.eventSink(ShowcaseEvent.ToggleStreaming) },
                        ) {
                            Text(
                                text =
                                    if (state.isStreamingActive) {
                                        "Pause"
                                    } else if (progressFraction >= 1f) {
                                        "Replay"
                                    } else {
                                        "Play Stream"
                                    },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }

                        IconButton(
                            onClick = { state.eventSink(ShowcaseEvent.ResetStreaming) },
                            enabled = state.streamingCode.isNotEmpty(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Stream",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Speed Multiplier Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1.0f, 2.0f, 5.0f).forEach { speed ->
                            FilterChip(
                                selected = state.streamingSpeedMultiplier == speed,
                                onClick = { state.eventSink(ShowcaseEvent.SetStreamingSpeed(speed)) },
                                label = {
                                    Text(
                                        text = "${speed.toInt()}x",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }

                // Progress Indicator
                if (state.isStreamingActive) {
                    LinearWavyProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text =
                            when {
                                state.isStreamingActive -> "Streaming... (${(progressFraction * 100).toInt()}%)"
                                progressFraction >= 1f -> "Stream completed"
                                state.streamingCode.isEmpty() -> "Ready to stream"
                                else -> "Paused (${(progressFraction * 100).toInt()}%)"
                            },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${state.streamingCode.length} / ${fullTargetCode.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Live StreamingCodeBlock
        val displayCode =
            if (state.streamingCode.isEmpty()) {
                "# Press 'Play Stream' above to start token simulation"
            } else {
                state.streamingCode
            }
        StreamingCodeBlock(
            code = displayCode,
            language = "python",
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
        )

        // Action Buttons Row
        SampleActionsBar(
            sample =
                ShowcaseSamples.pythonSample.copy(
                    title = "Streaming Python Pipeline",
                    code = fullTargetCode,
                ),
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = fullTargetCode,
                        language = "python",
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(
                    ShowcaseEvent.SaveToNotebook(
                        ShowcaseSamples.pythonSample.copy(
                            title = "Streaming Python Pipeline",
                            code = fullTargetCode,
                        ),
                    ),
                )
            },
        )
    }
}

@Composable
private fun MetricsSummaryCard(
    parseDurationMs: Long?,
    lineCount: Int,
    charCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetricItem(
                label = "Parse Time",
                value = parseDurationMs?.let { "${it}ms" } ?: "< 25ms",
            )
            MetricItem(
                label = "Lines",
                value = "$lineCount",
            )
            MetricItem(
                label = "Chars",
                value = "$charCount",
            )
            MetricItem(
                label = "Engine",
                value = "Warmed",
            )
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SampleActionsBar(
    sample: ShowcaseSample,
    onOpenInEditor: () -> Unit,
    onSaveToNotebook: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onSaveToNotebook,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Save to Notebook",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        OutlinedButton(
            onClick = onOpenInEditor,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Open in Editor",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun ShowcaseContentPreview() {
    HiLightTheme {
        ShowcaseContent(
            state =
                ShowcaseState(
                    selectedSection = ShowcaseSection.THEMES,
                    availableThemes = HiLightThemeRegistry.themes,
                    selectedThemeId = "tomorrow-night",
                    activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("tomorrow-night", isDark = true),
                    availableSamples = ShowcaseSamples.allSamples,
                    selectedSample = ShowcaseSamples.pythonSample,
                    appearanceSettings = AppearanceSettings.Default,
                    streamingCode = ShowcaseSamples.streamingSample.take(120),
                    isStreamingActive = true,
                    streamingSpeedMultiplier = 1.0f,
                    parseDurationMs = 18L,
                    isEngineWarmed = true,
                    eventSink = {},
                ),
        )
    }
}
