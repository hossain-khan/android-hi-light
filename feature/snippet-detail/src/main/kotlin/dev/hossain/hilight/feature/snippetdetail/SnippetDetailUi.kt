package dev.hossain.hilight.feature.snippetdetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.highlight.ui.LineConfig
import dev.hossain.highlight.ui.LineDecoration
import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
import dev.hossain.hilight.core.designsystem.component.ExpressiveEmptyState
import dev.hossain.hilight.core.designsystem.component.HiLightComposeDefaults
import dev.hossain.hilight.core.designsystem.component.PlaygroundOutputBottomSheet
import dev.hossain.hilight.core.designsystem.component.RecentBadge
import dev.hossain.hilight.core.designsystem.component.TagChip
import dev.hossain.hilight.core.designsystem.component.TopicEmblem
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.isScrollingUp
import dev.hossain.hilight.core.designsystem.component.languageDisplayName
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.export.SnippetExportBottomSheet
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.PlaygroundDiagnosticParser
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.zacsweers.metro.AppScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import dev.hossain.hilight.core.designsystem.R as DesignR

@CircuitInject(SnippetDetailScreen::class, AppScope::class)
@Composable
fun SnippetDetail(
    state: SnippetDetailState,
    modifier: Modifier = Modifier,
) {
    SnippetDetailContent(
        state = state,
        modifier = modifier,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun SnippetDetailContent(
    state: SnippetDetailState,
    modifier: Modifier = Modifier,
) {
    val snippet = state.snippet
    val effectiveLanguage = snippet?.language ?: snippet?.detectedLanguage ?: "plaintext"

    var showExportSheet by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scrollState = rememberScrollState()
    val isFabExpanded by scrollState.isScrollingUp()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { message ->
            val result =
                snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = state.snackbarActionLabel,
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) {
                state.eventSink(SnippetDetailEvent.UndoToggleSaved)
            } else {
                state.eventSink(SnippetDetailEvent.DismissSnackbar)
            }
        }
    }

    // Collapse top bar title when the page's large headline is visible at top of scroll
    val showTopBarTitle by remember {
        computedStateOf { scrollState.value > 48 }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(
                        visible = showTopBarTitle,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Text(
                            text = snippet?.title ?: "Snippet",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(SnippetDetailEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    if (snippet != null) {
                        IconButton(onClick = { state.eventSink(SnippetDetailEvent.AskAi) }) {
                            Icon(
                                painter = painterResource(DesignR.drawable.chatbot_24dp),
                                contentDescription = "Ask AI about snippet",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = { state.eventSink(SnippetDetailEvent.ToggleSaved) }) {
                            Icon(
                                painter =
                                    painterResource(
                                        if (snippet.isSaved) DesignR.drawable.bookmark_24dp else DesignR.drawable.bookmark_border_24dp,
                                    ),
                                contentDescription = if (snippet.isSaved) "Saved in notebook" else "Save to notebook (keep permanently)",
                                tint =
                                    if (snippet.isSaved) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                            )
                        }
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Export to GitHub Gist") },
                                    leadingIcon = {
                                        Icon(
                                            painter =
                                                painterResource(
                                                    DesignR.drawable.ic_github_gist_24dp,
                                                ),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        state.eventSink(SnippetDetailEvent.ExportToGist)
                                    },
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Delete snippet",
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        state.eventSink(SnippetDetailEvent.RequestDelete)
                                    },
                                )
                            }
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
            )
        },
        floatingActionButton = {
            if (snippet != null) {
                ExtendedFloatingActionButton(
                    onClick = { state.eventSink(SnippetDetailEvent.EditSnippet) },
                    expanded = isFabExpanded,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                        )
                    },
                    text = { Text("Edit snippet") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularWavyProgressIndicator(modifier = Modifier.size(36.dp))
                }
            }

            snippet == null -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    ExpressiveEmptyState(
                        icon = Icons.Default.Info,
                        title = "Snippet not found",
                        description = "This snippet may have been deleted or the link is invalid.",
                        actionLabel = "Back to snippets",
                        onAction = { state.eventSink(SnippetDetailEvent.NavigateBack) },
                    )
                }
            }

            else -> {
                val canvasGlowColor = languageThemeColor(snippet.language, MaterialTheme.colorScheme)
                val layoutDirection = LocalLayoutDirection.current
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                bottom = innerPadding.calculateBottomPadding(),
                            ).ambientRadialScrim(color = canvasGlowColor),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(
                                    start = innerPadding.calculateStartPadding(layoutDirection),
                                    end = innerPadding.calculateEndPadding(layoutDirection),
                                ).verticalScroll(scrollState)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                    ) {
                        // Header title
                        Text(
                            text = snippet.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        // Secondary timeline & metrics subtitle
                        val lineCount = remember(snippet.code) { snippet.code.lines().size }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = formatDate(snippet.updatedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )

                            Text(
                                text = "$lineCount ${if (lineCount == 1) "line" else "lines"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val effectiveLanguage = snippet.language ?: snippet.detectedLanguage ?: "plaintext"
                        val isAutoDetected = snippet.language == null && snippet.detectedLanguage != null

                        val sourceLabel =
                            if (snippet.source != SnippetSource.AUTHORED) {
                                when (snippet.source) {
                                    SnippetSource.SHARED -> "Shared"
                                    SnippetSource.FILE -> "Imported"
                                    SnippetSource.CHAT -> "AI"
                                    SnippetSource.URL -> "Web"
                                    SnippetSource.AUTHORED -> ""
                                }
                            } else {
                                ""
                            }

                        val displayTags =
                            remember(snippet.tags, effectiveLanguage) {
                                val langLower = effectiveLanguage.lowercase()
                                val langDisplayLower = languageDisplayName(effectiveLanguage).lowercase()
                                snippet.tags.filterNot { tag ->
                                    val tagNameLower = tag.name.lowercase().removePrefix("#")
                                    tagNameLower == langLower || tagNameLower == langDisplayLower
                                }
                            }

                        // Categorical badges and tags in a responsive wrapping layout
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            TopicEmblem(language = effectiveLanguage)

                            if (sourceLabel.isNotEmpty()) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ) {
                                    Text(
                                        text = sourceLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }

                            if (!snippet.isSaved) {
                                RecentBadge(onClick = { state.eventSink(SnippetDetailEvent.RecentBadgeClicked) })
                            }

                            displayTags.forEach { tag ->
                                TagChip(tag = tag.name)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Main Code Block UI container
                        val actionButtonContainerSize: Dp = 32.dp
                        val actionButtonIconSize: Dp = 20.dp
                        val errorLineConfig =
                            remember(state.executionResult, lineCount) {
                                val compilationError = state.executionResult as? PlaygroundExecutionResult.CompilationError
                                val errorLines =
                                    if (compilationError != null) {
                                        PlaygroundDiagnosticParser.extractErrorLines(
                                            diagnostic = compilationError.diagnostic,
                                            maxLine = lineCount,
                                        )
                                    } else {
                                        emptySet()
                                    }
                                if (errorLines.isNotEmpty()) {
                                    LineConfig.highlighted(
                                        lines = errorLines,
                                        decoration = LineDecoration.Error,
                                    )
                                } else {
                                    LineConfig.Default
                                }
                            }
                        CodeBlock(
                            code = snippet.code,
                            language = effectiveLanguage,
                            appearanceSettings = state.appearanceSettings,
                            isAutoDetected = isAutoDetected,
                            lineConfig = errorLineConfig,
                            actions = { onCopy ->
                                if (state.isPlaygroundSupported) {
                                    IconButton(
                                        onClick = { state.eventSink(SnippetDetailEvent.RunCode()) },
                                        modifier = Modifier.size(actionButtonContainerSize),
                                    ) {
                                        Icon(
                                            painter = painterResource(DesignR.drawable.play_arrow_24dp),
                                            contentDescription = "Run code snippet",
                                            modifier = Modifier.size(actionButtonIconSize),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showExportSheet = true },
                                    modifier = Modifier.size(actionButtonContainerSize),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Export snippet as image",
                                        modifier = Modifier.size(actionButtonIconSize),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = { onCopy.invoke() },
                                    modifier = Modifier.size(actionButtonContainerSize),
                                ) {
                                    Icon(
                                        painter = painterResource(DesignR.drawable.content_copy_24dp),
                                        contentDescription = "Copy Code Block",
                                        modifier = Modifier.size(actionButtonIconSize),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                        )

                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }
    }

    if (showExportSheet && snippet != null) {
        SnippetExportBottomSheet(
            code = snippet.code,
            language = snippet.language ?: "kotlin",
            title = snippet.title,
            initialThemeId = state.appearanceSettings.darkThemeId,
            initialShowLineNumbers = state.appearanceSettings.showLineNumbers,
            appearanceSettings = state.appearanceSettings,
            onExportGist = { state.eventSink(SnippetDetailEvent.ExportToGist) },
            onDismissRequest = { showExportSheet = false },
        )
    }

    if (state.showOutputSheet && snippet != null) {
        PlaygroundOutputBottomSheet(
            language = effectiveLanguage,
            result = state.executionResult,
            isLoading = state.isExecutingCode,
            attributionNotice = state.attributionNotice,
            upstreamUrl = state.upstreamUrl,
            onRerun = { bypassCache ->
                state.eventSink(SnippetDetailEvent.RunCode(bypassCache = bypassCache))
            },
            onDismiss = { state.eventSink(SnippetDetailEvent.DismissOutputSheet) },
        )
    }

    if (state.showDeleteConfirmation && snippet != null) {
        AlertDialog(
            onDismissRequest = { state.eventSink(SnippetDetailEvent.DismissDeleteDialog) },
            properties = HiLightComposeDefaults.DefaultDialogProperties,
            title = { Text("Delete snippet?") },
            text = {
                Text(
                    "Are you sure you want to delete \"${snippet.title}\"? This action cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { state.eventSink(SnippetDetailEvent.ConfirmDelete) },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { state.eventSink(SnippetDetailEvent.DismissDeleteDialog) },
                ) {
                    Text("Cancel")
                }
            },
        )
    }
}

private fun formatDate(epochMs: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(epochMs))
}

@ThemePreviews
@Composable
private fun SnippetDetailPreview() {
    val sampleSnippet =
        Snippet(
            id = 1L,
            title = "Binary Search in Kotlin",
            code =
                """
                fun binarySearch(arr: IntArray, target: Int): Int {
                    var low = 0
                    var high = arr.size - 1
                    while (low <= high) {
                        val mid = (low + high) ushr 1
                        val midVal = arr[mid]
                        if (midVal < target) low = mid + 1
                        else if (midVal > target) high = mid - 1
                        else return mid
                    }
                    return -1
                }
                """.trimIndent(),
            language = "kotlin",
            tags = listOf(Tag(name = "algorithms"), Tag(name = "search")),
            isSaved = true,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            lastViewedAt = 1700000000000L,
        )

    HiLightTheme {
        SnippetDetailContent(
            state =
                SnippetDetailState(
                    snippet = sampleSnippet,
                ),
        )
    }
}

@ThemePreviews
@Composable
private fun SnippetDetailAutoDetectedPreview() {
    val sampleSnippet =
        Snippet(
            id = 2L,
            title = "Shared Snippet",
            code =
                """
                const fs = require('fs').promises;
                const path = require('path');
                """.trimIndent(),
            language = null,
            detectedLanguage = "javascript",
            tags = listOf(Tag(name = "node"), Tag(name = "fs")),
            isSaved = false,
            source = SnippetSource.SHARED,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            lastViewedAt = 1700000000000L,
        )

    HiLightTheme {
        SnippetDetailContent(
            state =
                SnippetDetailState(
                    snippet = sampleSnippet,
                ),
        )
    }
}

@DevicePreviews
@Composable
private fun SnippetDetailDevicePreview() {
    SnippetDetailPreview()
}
