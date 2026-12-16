package dev.hossain.hilight.feature.gist.detail

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
import dev.hossain.hilight.core.designsystem.component.HiLightComposeDefaults
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.GistOwner
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.zacsweers.metro.AppScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import dev.hossain.hilight.core.designsystem.R as DesignR

@OptIn(ExperimentalMaterial3Api::class)
@CircuitInject(GistDetailScreen::class, AppScope::class)
@Composable
fun GistDetailUi(
    state: GistDetailState,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            state.eventSink(GistDetailEvent.DismissMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(state.gist?.displayTitle ?: "Gist Detail") },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(GistDetailEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    val activeFile =
                        state.gist?.let { gist ->
                            gist.files.getOrNull(state.selectedFileIndex) ?: gist.files.firstOrNull()
                        }
                    if (activeFile != null && activeFile.content.isNotBlank()) {
                        IconButton(onClick = { state.eventSink(GistDetailEvent.AskAiClicked) }) {
                            Icon(
                                painter = painterResource(DesignR.drawable.chatbot_24dp),
                                contentDescription = "Ask AI about file",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    state.gist?.htmlUrl?.let { url ->
                        IconButton(onClick = { uriHandler.openUri(url) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Open in browser",
                            )
                        }
                    }

                    IconButton(onClick = { state.eventSink(GistDetailEvent.EditGistClicked) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Gist",
                        )
                    }

                    IconButton(onClick = { showDeleteConfirmation = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Gist",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
            )
        },
    ) { innerPadding ->
        if (state.isLoading && state.gist == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (state.gist != null) {
            val gist = state.gist
            val layoutDirection = LocalLayoutDirection.current
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                        ).ambientRadialScrim(color = MaterialTheme.colorScheme.secondary),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                start = innerPadding.calculateStartPadding(layoutDirection),
                                end = innerPadding.calculateEndPadding(layoutDirection),
                            ).verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Header Metadata Card
                    GistHeaderCard(gist = gist)

                    // Multi-file Tabs
                    if (gist.files.size > 1) {
                        SecondaryScrollableTabRow(
                            selectedTabIndex = state.selectedFileIndex.coerceIn(0, gist.files.size - 1),
                            edgePadding = 0.dp,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            gist.files.forEachIndexed { index, file ->
                                Tab(
                                    selected = state.selectedFileIndex == index,
                                    onClick = { state.eventSink(GistDetailEvent.SelectFile(index)) },
                                    text = {
                                        Text(
                                            text = file.filename,
                                            fontWeight = if (state.selectedFileIndex == index) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Active File View
                    val activeFile = gist.files.getOrNull(state.selectedFileIndex) ?: gist.files.firstOrNull()
                    if (activeFile != null) {
                        Crossfade(
                            targetState = activeFile,
                            label = "GistFileSwitch",
                        ) { file ->
                            ActiveFileCard(
                                file = file,
                                gist = gist,
                                appearanceSettings = state.appearanceSettings,
                                isImporting = state.isImporting,
                                onImportFile = { state.eventSink(GistDetailEvent.ImportActiveFileToNotebook) },
                                onImportAll = { state.eventSink(GistDetailEvent.ImportAllFilesToNotebook) },
                            )
                        }
                    }
                }
            }
        }

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                properties = HiLightComposeDefaults.DefaultDialogProperties,
                title = { Text("Delete Gist?") },
                text = { Text("This will permanently delete this Gist from GitHub and your local cache. This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirmation = false
                            state.eventSink(GistDetailEvent.DeleteGistClicked)
                        },
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }
}

@Composable
private fun GistHeaderCard(
    gist: Gist,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = gist.owner?.login ?: "Unknown Author",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    val formatted =
                        remember(gist.updatedAt) {
                            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(gist.updatedAt))
                        }
                    Text(
                        text = "Updated $formatted",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (!gist.isPublic) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Secret",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Secret",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            gist.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ActiveFileCard(
    file: GistFile,
    gist: Gist,
    appearanceSettings: AppearanceSettings,
    isImporting: Boolean,
    onImportFile: () -> Unit,
    onImportAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Syntax highlighted code block with unified file header
            CodeBlock(
                code = file.content,
                language = file.language?.lowercase() ?: "text",
                appearanceSettings = appearanceSettings,
                header = { onCopy ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = file.filename,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )

                            file.language?.let { lang ->
                                LanguageChip(language = lang)
                            }
                        }

                        SyntaxHighlightedCodeDefaults.CopyButton(onClick = onCopy)
                    }
                },
            )

            // Import actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onImportFile,
                    enabled = !isImporting,
                    modifier = Modifier.weight(1f),
                ) {
                    if (isImporting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Import File")
                    }
                }

                if (gist.files.size > 1) {
                    OutlinedButton(
                        onClick = onImportAll,
                        enabled = !isImporting,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Import All (${gist.files.size})")
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun GistDetailUiPreview() {
    HiLightTheme {
        GistDetailUi(
            state =
                GistDetailState(
                    gistId = "mock-id",
                    gist =
                        Gist(
                            id = "mock-id",
                            description = "Multi-file Utility Gist",
                            isPublic = true,
                            htmlUrl = "https://gist.github.com/mock-id",
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis(),
                            owner = GistOwner("octocat"),
                            files =
                                listOf(
                                    GistFile(
                                        filename = "MathUtils.kt",
                                        language = "Kotlin",
                                        content = "fun fib(n: Int): Long = if (n <= 1) n.toLong() else fib(n - 1) + fib(n - 2)",
                                    ),
                                    GistFile(
                                        filename = "StringUtils.kt",
                                        language = "Kotlin",
                                        content = "fun String.slug() = lowercase().replace(' ', '-')",
                                    ),
                                ),
                        ),
                ),
        )
    }
}
