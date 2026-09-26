package dev.hossain.hilight.feature.snippetlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.hilight.core.designsystem.component.ExpressiveEmptyState
import dev.hossain.hilight.core.designsystem.component.SnippetCard
import dev.hossain.hilight.core.designsystem.component.SnippetCompactCard
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.isScrollingUp
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import dev.hossain.hilight.core.designsystem.R as DesignR

private const val TAG = "SnippetList"

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetList(
    state: SnippetListState,
    modifier: Modifier = Modifier,
) {
    var isSearchActive by remember {
        mutableStateOf(state.searchQuery.isNotBlank() || state.selectedLanguage != null || state.selectedTag != null)
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val gridState = rememberLazyGridState()
    val isFabExpanded by gridState.isScrollingUp()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { message ->
            android.util.Log.d(TAG, "Showing snackbar: '$message'")
            val result =
                snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) {
                android.util.Log.d(TAG, "Undo action tapped, restoring snippet")
                state.eventSink(SnippetListEvent.UndoDelete)
            } else {
                android.util.Log.d(TAG, "Snackbar dismissed, clearing snackbar state")
                state.eventSink(SnippetListEvent.DismissSnackbar)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Snippet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    actions = {
                        if (state.hasSnippets) {
                            IconButton(onClick = {
                                isSearchActive = !isSearchActive
                                if (!isSearchActive) {
                                    state.eventSink(SnippetListEvent.UpdateSearchQuery(""))
                                    state.eventSink(SnippetListEvent.SelectLanguage(null))
                                    state.eventSink(SnippetListEvent.SelectTag(null))
                                }
                            }) {
                                if (isSearchActive) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Close search and filter",
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(DesignR.drawable.search_filter_24dp),
                                        contentDescription = "Search and filter snippets",
                                    )
                                }
                            }

                            IconButton(onClick = {
                                state.eventSink(SnippetListEvent.ToggleViewMode)
                            }) {
                                val isCompact = state.viewMode == SnippetListViewMode.COMPACT
                                Icon(
                                    painter =
                                        painterResource(
                                            if (isCompact) {
                                                DesignR.drawable.view_agenda_24dp
                                            } else {
                                                DesignR.drawable.view_list_24dp
                                            },
                                        ),
                                    contentDescription =
                                        if (isCompact) {
                                            "Switch to card preview view"
                                        } else {
                                            "Switch to compact list view"
                                        },
                                )
                            }
                        }
                        IconButton(onClick = {
                            state.eventSink(SnippetListEvent.OpenSettingsClicked)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                            )
                        }
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                )

                AnimatedVisibility(visible = isSearchActive && state.hasSnippets) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = { state.eventSink(SnippetListEvent.UpdateSearchQuery(it)) },
                                placeholder = { Text("Search title or code…") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { state.eventSink(SnippetListEvent.UpdateSearchQuery("")) }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear query")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (state.availableLanguages.isNotEmpty() || state.availableTags.isNotEmpty() || state.selectedLanguage != null ||
                            state.selectedTag != null
                        ) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (state.selectedLanguage != null || state.selectedTag != null) {
                                    SuggestionChip(
                                        onClick = {
                                            state.eventSink(SnippetListEvent.SelectLanguage(null))
                                            state.eventSink(SnippetListEvent.SelectTag(null))
                                        },
                                        label = { Text("Clear filter") },
                                        icon = {
                                            Icon(
                                                Icons.Default.Clear,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                    )
                                }

                                state.availableLanguages.forEach { language ->
                                    FilterChip(
                                        selected = state.selectedLanguage == language,
                                        onClick = {
                                            val next = if (state.selectedLanguage == language) null else language
                                            state.eventSink(SnippetListEvent.SelectLanguage(next))
                                        },
                                        label = { Text(language.uppercase()) },
                                    )
                                }

                                state.availableTags.forEach { tag ->
                                    FilterChip(
                                        selected = state.selectedTag == tag,
                                        onClick = {
                                            val next = if (state.selectedTag == tag) null else tag
                                            state.eventSink(SnippetListEvent.SelectTag(next))
                                        },
                                        label = { Text("#${tag.trimStart('#')}") },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { state.eventSink(SnippetListEvent.CreateSnippetClicked) },
                expanded = isFabExpanded,
                icon = {
                    Icon(Icons.Default.Add, contentDescription = null)
                },
                text = { Text("New snippet") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
    ) { innerPadding ->
        val canvasGlowColor =
            state.selectedLanguage?.let {
                languageThemeColor(it, MaterialTheme.colorScheme)
            } ?: MaterialTheme.colorScheme.primary

        val layoutDirection = LocalLayoutDirection.current
        val startPadding = innerPadding.calculateStartPadding(layoutDirection)
        val endPadding = innerPadding.calculateEndPadding(layoutDirection)

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding(),
                    ).ambientRadialScrim(color = canvasGlowColor),
        ) {
            val hasActiveFilter =
                state.searchQuery.isNotBlank() ||
                    state.selectedLanguage != null ||
                    state.selectedTag != null
            when {
                state.snippets.isEmpty() && hasActiveFilter -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(
                                    start = startPadding,
                                    end = endPadding,
                                ).verticalScroll(rememberScrollState())
                                .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ExpressiveEmptyState(
                            icon = Icons.Default.Search,
                            title = "No matching snippets",
                            description = "No snippets match your current search query or active filters.",
                            actionLabel = "Clear filters",
                            onAction = {
                                state.eventSink(SnippetListEvent.UpdateSearchQuery(""))
                                state.eventSink(SnippetListEvent.SelectLanguage(null))
                                state.eventSink(SnippetListEvent.SelectTag(null))
                            },
                        )
                    }
                }

                state.snippets.isEmpty() -> {
                    FirstLaunchEmptyState(
                        onCreateSnippet = { state.eventSink(SnippetListEvent.CreateSnippetClicked) },
                        onPaste = { state.eventSink(SnippetListEvent.PasteSnippetClicked) },
                        onAskAi = { state.eventSink(SnippetListEvent.AskAiAssistantClicked) },
                        onOpenShowcase = { state.eventSink(SnippetListEvent.OpenShowcaseClicked) },
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(
                                    start = startPadding,
                                    end = endPadding,
                                ),
                    )
                }

                else -> {
                    val isCompact = state.viewMode == SnippetListViewMode.COMPACT
                    val itemSpacing = if (isCompact) 8.dp else 16.dp

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        modifier = Modifier.fillMaxSize(),
                        state = gridState,
                        contentPadding =
                            PaddingValues(
                                start = 16.dp + startPadding,
                                top = 16.dp,
                                end = 16.dp + endPadding,
                                bottom = 88.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                        verticalArrangement = Arrangement.spacedBy(itemSpacing),
                    ) {
                        items(state.snippets, key = { it.id }) { snippet ->
                            val dismissState = rememberSwipeToDismissBoxState()

                            LaunchedEffect(dismissState.currentValue) {
                                if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                    android.util.Log.d(
                                        TAG,
                                        "Snippet swiped to delete: id=${snippet.id}, title='${snippet.title}'",
                                    )
                                    state.eventSink(SnippetListEvent.DeleteSnippet(snippet.id))
                                    dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                modifier = Modifier.animateItem(),
                                backgroundContent = {
                                    val alignment =
                                        when (dismissState.dismissDirection) {
                                            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart

                                            SwipeToDismissBoxValue.EndToStart,
                                            SwipeToDismissBoxValue.Settled,
                                            -> Alignment.CenterEnd
                                        }
                                    val shape =
                                        if (isCompact) {
                                            MaterialTheme.shapes.small
                                        } else {
                                            MaterialTheme.shapes.medium
                                        }
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .clip(shape)
                                                .background(MaterialTheme.colorScheme.errorContainer),
                                        contentAlignment = alignment,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 20.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete snippet",
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                            Text(
                                                text = "Delete",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                },
                            ) {
                                val effectiveLanguage = snippet.language ?: snippet.detectedLanguage.orEmpty()
                                val sourceLabel =
                                    if (snippet.source != SnippetSource.AUTHORED) {
                                        when (snippet.source) {
                                            SnippetSource.SHARED -> "Shared"
                                            SnippetSource.FILE -> "Imported"
                                            SnippetSource.CHAT -> "AI"
                                            SnippetSource.URL -> "Web"
                                            SnippetSource.AUTHORED -> null
                                        }
                                    } else {
                                        null
                                    }

                                if (isCompact) {
                                    SnippetCompactCard(
                                        title = snippet.title.ifBlank { "Untitled Snippet" },
                                        language = effectiveLanguage,
                                        sourceLabel = sourceLabel,
                                        updatedAtFormatted = formatTimestamp(snippet.updatedAt),
                                        tags = snippet.tags.map { it.name },
                                        isFavorite = snippet.isSaved,
                                        onClick = { state.eventSink(SnippetListEvent.SnippetClicked(snippet.id)) },
                                        onFavoriteClick = { state.eventSink(SnippetListEvent.ToggleSave(snippet.id, !snippet.isSaved)) },
                                    )
                                } else {
                                    SnippetCard(
                                        title = snippet.title.ifBlank { "Untitled Snippet" },
                                        language = effectiveLanguage,
                                        sourceLabel = sourceLabel,
                                        updatedAtFormatted = formatTimestamp(snippet.updatedAt),
                                        tags = snippet.tags.map { it.name },
                                        isFavorite = snippet.isSaved,
                                        onClick = { state.eventSink(SnippetListEvent.SnippetClicked(snippet.id)) },
                                        onFavoriteClick = { state.eventSink(SnippetListEvent.ToggleSave(snippet.id, !snippet.isSaved)) },
                                        codePreview = {
                                            val previewLines = snippet.code.lines()
                                            val hasOverflow = previewLines.size >= 3 || snippet.code.length > 80
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(max = 110.dp)
                                                        .clip(MaterialTheme.shapes.small),
                                            ) {
                                                CodeBlock(
                                                    code = previewLines.take(4).joinToString("\n"),
                                                    language = effectiveLanguage.ifBlank { "plaintext" },
                                                    appearanceSettings = state.appearanceSettings,
                                                    showLanguage = false,
                                                    showCopyButton = false,
                                                )
                                                if (hasOverflow) {
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .height(30.dp)
                                                                .align(Alignment.BottomCenter)
                                                                .background(
                                                                    Brush.verticalGradient(
                                                                        colors =
                                                                            listOf(
                                                                                Color.Transparent,
                                                                                MaterialTheme.colorScheme.surfaceContainerLowest,
                                                                            ),
                                                                    ),
                                                                ),
                                                    )
                                                }
                                            }
                                        },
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
private fun FirstLaunchEmptyState(
    onCreateSnippet: () -> Unit,
    onPaste: () -> Unit,
    onAskAi: () -> Unit,
    onOpenShowcase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ExpressiveEmptyState(
            icon = Icons.Default.Edit,
            title = "Your Code Notebook is Empty",
            description = "Snippets you create, paste, or open from other apps will appear here automatically.",
        )

        HighlightPreviewStrip(onOpenShowcase = onOpenShowcase)

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ElevatedCard(
                onClick = onCreateSnippet,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Create new snippet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Write code with live syntax highlighting",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            ElevatedCard(
                onClick = onPaste,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Paste from clipboard",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Create a snippet directly from copied text",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            ElevatedCard(
                onClick = onAskAi,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask AI Assistant",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Generate and explain code through chat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Describes a single preview tile shown in the [HighlightPreviewStrip]. */
private data class PreviewTile(
    val language: String,
    val label: String,
    val lightTheme: HighlightTheme,
    val darkTheme: HighlightTheme,
    val lightThemeName: String,
    val darkThemeName: String,
    val code: String,
)

/**
 * A horizontally-scrollable row of live [CodeBlock] previews rendered in different theme pairs
 * and languages. Each tile respects the system light/dark theme — no light theme is shown in dark
 * mode and vice versa.
 *
 * Shown on the first-launch empty state to give new users an immediate glimpse of the
 * compose-highlight library before they create their first snippet.
 * Tapping any tile or the attribution label opens the full library Showcase.
 */
@Composable
private fun HighlightPreviewStrip(
    onOpenShowcase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()

    // Four theme pairs — each pair has a light and dark variant driven by the system theme.
    // Pair 1: Tomorrow (Light / Night)
    // Pair 2: GitHub   (Light / Dark)
    // Pair 3: Atom One (Light / Dark)
    // Pair 4: Alucard  (Light) / Dracula (Dark)
    val tiles =
        remember {
            listOf(
                PreviewTile(
                    language = "kotlin",
                    label = "Kotlin",
                    lightTheme = HighlightTheme.tomorrow(),
                    darkTheme = HighlightTheme.tomorrowNight(),
                    lightThemeName = "Tomorrow",
                    darkThemeName = "Tomorrow Night",
                    code =
                        """
                        fun greet(name: String): String {
                            val msg = "Hello, ${'$'}name!"
                            return msg
                        }
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "python",
                    label = "Python",
                    lightTheme = HighlightTheme.githubLight(),
                    darkTheme = HighlightTheme.githubDark(),
                    lightThemeName = "GitHub Light",
                    darkThemeName = "GitHub Dark",
                    code =
                        """
                        def fibonacci(n: int) -> int:
                            if n <= 1:
                                return n
                            return fibonacci(n - 1) + fibonacci(n - 2)
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "typescript",
                    label = "TypeScript",
                    lightTheme = HighlightTheme.atomOneLight(),
                    darkTheme = HighlightTheme.atomOneDark(),
                    lightThemeName = "Atom One Light",
                    darkThemeName = "Atom One Dark",
                    code =
                        """
                        type Result<T> =
                          | { ok: true; value: T }
                          | { ok: false; error: string }
                          | { ok: "pending"; progress: number };
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "rust",
                    label = "Rust",
                    lightTheme = HighlightTheme.alucardLight(),
                    darkTheme = HighlightTheme.draculaDark(),
                    lightThemeName = "Alucard Light",
                    darkThemeName = "Dracula",
                    code =
                        """
                        fn main() {
                            let msg = String::from("Hello");
                            println!("{}", msg);
                        }
                        """.trimIndent(),
                ),
            )
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Responsive card width: show 1 card + ~30% peek on phones, ~2 on landscape/medium,
            // ~3 on tablets — so the strip always hints at more content to scroll.
            val cardWidth =
                when {
                    maxWidth < 600.dp -> maxWidth * 0.72f

                    // phone portrait & landscape
                    maxWidth < 840.dp -> maxWidth * 0.45f

                    // small tablet
                    else -> maxWidth * 0.30f // large tablet
                }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(tiles) { tile ->
                    val activeTheme = if (isDark) tile.darkTheme else tile.lightTheme

                    // CodeBlock already renders the language chip in its header —
                    // no separate label row needed. Line numbers are explicitly disabled
                    // regardless of user settings to keep the compact preview tiles clean.
                    CodeBlock(
                        code = tile.code,
                        language = tile.language,
                        appearanceSettings = LocalAppearanceSettings.current.copy(showLineNumbers = false),
                        highlightTheme = activeTheme,
                        showCopyButton = false,
                        onLanguageClick = onOpenShowcase,
                        modifier =
                            Modifier
                                .width(cardWidth)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClick = onOpenShowcase),
                    )
                }
            }
        }

        // Attribution
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenShowcase)
                    .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Powered by ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "compose-highlight",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "➡ Explore",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "Recently"
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

@DevicePreviews
@ThemePreviews
@Composable
private fun SnippetListEmptyPreview() {
    HiLightTheme(dynamicColor = false) {
        SnippetList(
            state = SnippetListState(),
        )
    }
}

@DevicePreviews
@ThemePreviews
@Composable
private fun SnippetListPopulatedPreview() {
    HiLightTheme(dynamicColor = false) {
        SnippetList(
            state =
                SnippetListState(
                    snippets =
                        listOf(
                            Snippet(
                                id = 1L,
                                title = "Quick sort implementation",
                                code = "fun <T : Comparable<T>> List<T>.quickSort(): List<T> = ...",
                                language = "kotlin",
                                tags = listOf(Tag(name = "algorithms"), Tag(name = "kotlin")),
                                isSaved = true,
                                createdAt = System.currentTimeMillis() - 3600000,
                                updatedAt = System.currentTimeMillis() - 1800000,
                                lastViewedAt = System.currentTimeMillis(),
                            ),
                        ),
                    availableLanguages = listOf("kotlin", "python"),
                    availableTags = listOf("algorithms", "compose"),
                ),
        )
    }
}

@DevicePreviews
@ThemePreviews
@Composable
private fun SnippetListCompactPopulatedPreview() {
    HiLightTheme(dynamicColor = false) {
        SnippetList(
            state =
                SnippetListState(
                    snippets =
                        listOf(
                            Snippet(
                                id = 1L,
                                title = "Quick sort implementation",
                                code = "fun <T : Comparable<T>> List<T>.quickSort(): List<T> = ...",
                                language = "kotlin",
                                tags = listOf(Tag(name = "algorithms"), Tag(name = "kotlin")),
                                isSaved = true,
                                createdAt = System.currentTimeMillis() - 3600000,
                                updatedAt = System.currentTimeMillis() - 1800000,
                                lastViewedAt = System.currentTimeMillis(),
                            ),
                            Snippet(
                                id = 2L,
                                title = "FastAPI async streaming",
                                code = "async def stream_response(): ...",
                                language = "python",
                                tags = listOf(Tag(name = "backend")),
                                isSaved = false,
                                createdAt = System.currentTimeMillis() - 7200000,
                                updatedAt = System.currentTimeMillis() - 3600000,
                                lastViewedAt = System.currentTimeMillis(),
                            ),
                        ),
                    availableLanguages = listOf("kotlin", "python"),
                    availableTags = listOf("algorithms", "compose"),
                    viewMode = SnippetListViewMode.COMPACT,
                ),
        )
    }
}
