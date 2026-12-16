package dev.hossain.hilight.feature.chat

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.ChatThreadSummary
import dev.hossain.hilight.core.designsystem.R as DesignR

private const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L
private const val SEVEN_DAYS_MILLIS = 7L * ONE_DAY_MILLIS

private enum class ThreadTimeGroup(
    val label: String,
) {
    PINNED("Pinned"),
    TODAY("Today"),
    PREVIOUS_7_DAYS("Previous 7 Days"),
    OLDER("Older"),
}

private fun groupThreads(
    threads: List<ChatThreadSummary>,
    nowMillis: Long,
): List<Pair<ThreadTimeGroup, List<ChatThreadSummary>>> {
    val grouped = linkedMapOf<ThreadTimeGroup, MutableList<ChatThreadSummary>>()
    threads.forEach { summary ->
        val group =
            when {
                summary.thread.isPinned -> ThreadTimeGroup.PINNED
                nowMillis - summary.thread.updatedAt < ONE_DAY_MILLIS -> ThreadTimeGroup.TODAY
                nowMillis - summary.thread.updatedAt < SEVEN_DAYS_MILLIS -> ThreadTimeGroup.PREVIOUS_7_DAYS
                else -> ThreadTimeGroup.OLDER
            }
        grouped.getOrPut(group) { mutableListOf() }.add(summary)
    }
    return ThreadTimeGroup.entries.mapNotNull { group ->
        grouped[group]?.let { list -> group to list }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThreadHistoryBottomSheet(
    threads: List<ChatThreadSummary>,
    activeThreadId: String?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectThread: (String) -> Unit,
    onTogglePin: (ChatThreadSummary) -> Unit,
    onRequestRename: (ChatThreadSummary) -> Unit,
    onRequestDelete: (ChatThreadSummary) -> Unit,
    onRequestClearHistory: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        ThreadHistoryContent(
            threads = threads,
            activeThreadId = activeThreadId,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onNewChat = onNewChat,
            onSelectThread = onSelectThread,
            onTogglePin = onTogglePin,
            onRequestRename = onRequestRename,
            onRequestDelete = onRequestDelete,
            onRequestClearHistory = onRequestClearHistory,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(540.dp),
        )
    }
}

@Composable
internal fun ThreadHistoryContent(
    threads: List<ChatThreadSummary>,
    activeThreadId: String?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectThread: (String) -> Unit,
    onTogglePin: (ChatThreadSummary) -> Unit,
    onRequestRename: (ChatThreadSummary) -> Unit,
    onRequestDelete: (ChatThreadSummary) -> Unit,
    modifier: Modifier = Modifier,
    onRequestClearHistory: () -> Unit = {},
) {
    val nowMillis = remember(threads) { System.currentTimeMillis() }
    val groupedThreads = remember(threads, nowMillis) { groupThreads(threads, nowMillis) }

    Column(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Conversations",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (threads.isNotEmpty()) {
                    IconButton(onClick = onRequestClearHistory) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear History",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onNewChat,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(
                        painter = painterResource(DesignR.drawable.chat_add_24dp),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "New Chat",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Search conversations...",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )

        if (threads.isEmpty()) {
            ThreadHistoryEmptyState(
                isSearchActive = searchQuery.isNotBlank(),
                onNewChat = onNewChat,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                groupedThreads.forEach { (group, groupItems) ->
                    item(key = "header-${group.name}") {
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp),
                        )
                    }
                    items(
                        items = groupItems,
                        key = { it.thread.id },
                    ) { summary ->
                        ThreadSummaryCard(
                            summary = summary,
                            isSelected = summary.thread.id == activeThreadId,
                            onClick = { onSelectThread(summary.thread.id) },
                            onTogglePin = { onTogglePin(summary) },
                            onRename = { onRequestRename(summary) },
                            onDelete = { onRequestDelete(summary) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadSummaryCard(
    summary: ChatThreadSummary,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val containerColor =
        if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    val borderColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (summary.thread.isPinned) {
                        Icon(
                            painter = painterResource(DesignR.drawable.bookmark_24dp),
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = summary.thread.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val preview = summary.lastMessagePreview
                if (!preview.isNullOrBlank()) {
                    Text(
                        text = preview.replace('\n', ' '),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    summary.thread.language?.let { lang ->
                        val accent = languageThemeColor(lang, MaterialTheme.colorScheme)
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = accent.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = lang.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    val msgLabel =
                        if (summary.messageCount == 1) {
                            "1 message"
                        } else {
                            "${summary.messageCount} messages"
                        }
                    val relativeTime =
                        remember(summary.thread.updatedAt) {
                            DateUtils
                                .getRelativeTimeSpanString(
                                    summary.thread.updatedAt,
                                    System.currentTimeMillis(),
                                    DateUtils.MINUTE_IN_MILLIS,
                                    DateUtils.FORMAT_ABBREV_RELATIVE,
                                ).toString()
                        }
                    Text(
                        text = "$msgLabel • $relativeTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Conversation actions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(if (summary.thread.isPinned) "Unpin" else "Pin") },
                        leadingIcon = {
                            Icon(
                                painter =
                                    painterResource(
                                        if (summary.thread.isPinned) {
                                            DesignR.drawable.bookmark_24dp
                                        } else {
                                            DesignR.drawable.bookmark_border_24dp
                                        },
                                    ),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadHistoryEmptyState(
    isSearchActive: Boolean,
    onNewChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(DesignR.drawable.history_24dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isSearchActive) "No matching conversations" else "No saved conversations yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text =
                if (isSearchActive) {
                    "Try a different keyword or clear the search filter."
                } else {
                    "Your coding questions and AI responses are saved here automatically."
                },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (!isSearchActive) {
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = onNewChat) {
                Text("Start a Conversation")
            }
        }
    }
}

@Composable
internal fun RenameThreadDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var titleText by remember(initialTitle) { mutableStateOf(initialTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Conversation") },
        text = {
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                singleLine = true,
                placeholder = { Text("Conversation title") },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(titleText.trim()) },
                enabled = titleText.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
internal fun DeleteThreadDialog(
    threadTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Conversation?") },
        text = {
            Text("Delete \"$threadTitle\" and all of its messages? This cannot be undone.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
internal fun ClearChatHistoryDialog(
    totalCount: Int,
    unpinnedCount: Int,
    onClearUnpinned: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val pinnedCount = (totalCount - unpinnedCount).coerceAtLeast(0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Chat History?") },
        text = {
            val summary =
                if (pinnedCount > 0) {
                    "You have $totalCount saved conversations ($pinnedCount pinned). " +
                        "You can clear only unpinned conversations or delete all history."
                } else {
                    "Delete all $totalCount saved conversations and their messages? This cannot be undone."
                }
            Text(summary)
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (pinnedCount > 0 && unpinnedCount > 0) {
                    TextButton(onClick = onClearUnpinned) {
                        Text("Clear Unpinned")
                    }
                }
                TextButton(
                    onClick = onClearAll,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Clear All")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@ThemePreviews
@Composable
private fun ThreadHistoryContentPreview() {
    val now = System.currentTimeMillis()
    val sampleThreads =
        listOf(
            ChatThreadSummary(
                thread =
                    ChatThread(
                        id = "1",
                        title = "Kotlin Coroutine Dispatchers",
                        language = "kotlin",
                        isPinned = true,
                        createdAt = now - 3600_000L,
                        updatedAt = now - 600_000L,
                    ),
                messageCount = 6,
                lastMessagePreview = "Use Dispatchers.IO for blocking I/O and Dispatchers.Default for CPU work.",
            ),
            ChatThreadSummary(
                thread =
                    ChatThread(
                        id = "2",
                        title = "Rust borrowing and lifetimes",
                        language = "rust",
                        isPinned = false,
                        createdAt = now - 2 * ONE_DAY_MILLIS,
                        updatedAt = now - 2 * ONE_DAY_MILLIS,
                    ),
                messageCount = 4,
                lastMessagePreview = "Lifetimes tell the borrow checker how long references remain valid.",
            ),
        )
    HiLightTheme(dynamicColor = false) {
        Surface {
            ThreadHistoryContent(
                threads = sampleThreads,
                activeThreadId = "1",
                searchQuery = "",
                onSearchQueryChange = {},
                onNewChat = {},
                onSelectThread = {},
                onTogglePin = {},
                onRequestRename = {},
                onRequestDelete = {},
                modifier = Modifier.fillMaxWidth().height(420.dp),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ThreadHistoryEmptyPreview() {
    HiLightTheme(dynamicColor = false) {
        Surface {
            ThreadHistoryContent(
                threads = emptyList(),
                activeThreadId = null,
                searchQuery = "",
                onSearchQueryChange = {},
                onNewChat = {},
                onSelectThread = {},
                onTogglePin = {},
                onRequestRename = {},
                onRequestDelete = {},
                modifier = Modifier.fillMaxWidth().height(360.dp),
            )
        }
    }
}
