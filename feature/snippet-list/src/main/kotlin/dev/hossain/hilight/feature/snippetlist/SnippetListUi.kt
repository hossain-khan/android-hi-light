package dev.hossain.hilight.feature.snippetlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.ExpressiveEmptyState
import dev.hossain.hilight.core.designsystem.component.SnippetCard
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.zacsweers.metro.AppScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(SnippetListScreen::class, AppScope::class)
@Composable
fun SnippetList(
    state: SnippetListState,
    modifier: Modifier = Modifier,
) {
    var isSearchActive by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = "HiLight",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    actions = {
                        IconButton(onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) {
                                state.eventSink(SnippetListEvent.UpdateSearchQuery(""))
                            }
                        }) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Default.Clear else Icons.Default.Search,
                                contentDescription = if (isSearchActive) "Close search" else "Search snippets",
                            )
                        }
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                )

                AnimatedVisibility(visible = isSearchActive) {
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
                }

                PrimaryTabRow(
                    selectedTabIndex = state.selectedSection.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Tab(
                        selected = state.selectedSection == SnippetSection.RECENTS,
                        onClick = { state.eventSink(SnippetListEvent.SelectSection(SnippetSection.RECENTS)) },
                        text = { Text("Recents") },
                    )
                    Tab(
                        selected = state.selectedSection == SnippetSection.SAVED,
                        onClick = { state.eventSink(SnippetListEvent.SelectSection(SnippetSection.SAVED)) },
                        text = { Text("Saved") },
                    )
                }

                if (state.availableLanguages.isNotEmpty() || state.availableTags.isNotEmpty()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (state.selectedLanguage != null || state.selectedTag != null) {
                            SuggestionChip(
                                onClick = {
                                    state.eventSink(SnippetListEvent.SelectLanguage(null))
                                    state.eventSink(SnippetListEvent.SelectTag(null))
                                },
                                label = { Text("All") },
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
                                label = { Text("#$tag") },
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { state.eventSink(SnippetListEvent.CreateSnippetClicked) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(Icons.Default.Add, contentDescription = "New snippet")
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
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
                                .verticalScroll(rememberScrollState())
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
                        section = state.selectedSection,
                        onPaste = { state.eventSink(SnippetListEvent.PasteSnippetClicked) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(state.snippets, key = { it.id }) { snippet ->
                            SnippetCard(
                                title = snippet.title.ifBlank { "Untitled Snippet" },
                                language = snippet.language.orEmpty(),
                                updatedAtFormatted = formatTimestamp(snippet.updatedAt),
                                tags = snippet.tags.map { it.name },
                                isFavorite = snippet.isSaved,
                                onClick = { state.eventSink(SnippetListEvent.SnippetClicked(snippet.id)) },
                                onFavoriteClick = { state.eventSink(SnippetListEvent.ToggleSave(snippet.id, !snippet.isSaved)) },
                                codePreview = {
                                    CodeBlock(
                                        code = snippet.code.take(400),
                                        language = snippet.language.orEmpty(),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstLaunchEmptyState(
    section: SnippetSection,
    onPaste: () -> Unit,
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
            icon = Icons.Default.Info,
            title = if (section == SnippetSection.RECENTS) "No Recent Snippets" else "No Saved Snippets",
            description =
                if (section == SnippetSection.RECENTS) {
                    "Snippets you create, paste, or open from other apps will appear here automatically."
                } else {
                    "Curate your favorite code snippets by clicking the star on any recent snippet."
                },
        )

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.elevatedCardColors(
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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
                        Icons.Default.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Import from URL",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Coming in M5",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        Text(
                            text = "Fetch and highlight code from web links",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }

            ElevatedCard(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.elevatedCardColors(
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Ask AI Assistant",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Coming in M4",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        Text(
                            text = "Generate and explain code through chat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }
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
