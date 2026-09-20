package dev.hossain.hilight.feature.showcase

import android.content.ClipData
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.highlight.ui.CodeEditor
import dev.hossain.hilight.core.highlight.ui.StreamingCodeBlock
import dev.hossain.hilight.feature.showcase.model.ComposableApiRecipes
import dev.hossain.hilight.feature.showcase.model.ComposableRecipeId
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import kotlinx.coroutines.launch
import dev.hossain.hilight.core.designsystem.R as DesignR

private const val COMPOSE_HIGHLIGHT_DOCS_URL = "https://hossain-khan.github.io/android-compose-highlight/"

/**
 * Modal bottom sheet displaying the three public composables of `dev.hossain:compose-highlight`:
 * - [dev.hossain.highlight.ui.SyntaxHighlightedCode]
 * - [dev.hossain.highlight.ui.StreamingSyntaxHighlightedCode]
 * - [dev.hossain.highlight.ui.SyntaxHighlightedTextEditor]
 *
 * Provides live previews, copyable Compose usage snippets, and parameter references.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowcaseApiRecipesSheet(
    state: ShowcaseState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val handleDismiss: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = handleDismiss,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().imePadding().testTag("api-recipes-sheet"),
    ) {
        ShowcaseApiRecipesSheetContent(
            state = state,
            onDismiss = handleDismiss,
            onSelectRecipe = { recipeId ->
                focusManager.clearFocus()
                keyboardController?.hide()
                state.eventSink(ShowcaseEvent.SelectApiRecipe(recipeId))
            },
        )
    }
}

@Composable
internal fun ShowcaseApiRecipesSheetContent(
    state: ShowcaseState,
    onDismiss: () -> Unit,
    onSelectRecipe: (ComposableRecipeId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    val uriHandler = LocalUriHandler.current

    val currentRecipe = ComposableApiRecipes.getRecipe(state.selectedRecipeId)

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Header with title and close button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Composable Recipes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Public composables in compose-highlight",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("api-recipes-close"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close recipes",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Dependency Coordinate Pill
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gradle Dependency",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = ComposableApiRecipes.GRADLE_DEPENDENCY_COORDINATE,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                SyntaxHighlightedCodeDefaults.CopyButton(
                    onClick = {
                        coroutineScope.launch {
                            clipboard.setClipEntry(
                                ClipEntry(
                                    ClipData.newPlainText(
                                        "Gradle Dependency",
                                        ComposableApiRecipes.GRADLE_KOTLIN_DSL,
                                    ),
                                ),
                            )
                            state.eventSink(ShowcaseEvent.ShowMessage("Copied dependency to clipboard"))
                        }
                    },
                    modifier = Modifier.testTag("copy-gradle-dependency"),
                )
            }
        }

        // Tab Selector for the 3 Composable APIs
        SecondaryTabRow(
            selectedTabIndex = state.selectedRecipeId.ordinal,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ComposableRecipeId.entries.forEach { recipeId ->
                Tab(
                    selected = state.selectedRecipeId == recipeId,
                    onClick = { onSelectRecipe(recipeId) },
                    text = {
                        Text(
                            text = recipeId.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight =
                                if (state.selectedRecipeId == recipeId) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                        )
                    },
                )
            }
        }

        // Recipe Header & Description
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = currentRecipe.id.composableName,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = currentRecipe.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Live Interactive Preview Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Live Interactive Preview",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            when (currentRecipe.id) {
                ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE -> {
                    CodeBlock(
                        code = currentRecipe.sampleCode,
                        language = currentRecipe.sampleLanguage,
                        appearanceSettings = state.appearanceSettings,
                        modifier = Modifier.fillMaxWidth().testTag("recipe-static-preview"),
                    )
                }

                ComposableRecipeId.STREAMING_SYNTAX_HIGHLIGHTED_CODE -> {
                    StreamingCodeBlock(
                        code = state.streamingCode.ifEmpty { currentRecipe.sampleCode },
                        language = currentRecipe.sampleLanguage,
                        appearanceSettings = state.appearanceSettings,
                        modifier = Modifier.fillMaxWidth().testTag("recipe-streaming-preview"),
                    )
                }

                ComposableRecipeId.SYNTAX_HIGHLIGHTED_TEXT_EDITOR -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CodeEditor(
                            value = state.recipeEditorCode,
                            onValueChange = { state.eventSink(ShowcaseEvent.UpdateRecipeEditorCode(it)) },
                            language = currentRecipe.sampleLanguage,
                            appearanceSettings = state.appearanceSettings,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp, max = 200.dp)
                                    .testTag("recipe-live-editor"),
                        )
                        Text(
                            text = "Editable field above — test live syntax coloring as you type.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Copyable Jetpack Compose Usage Snippet
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Usage in Jetpack Compose",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            CodeBlock(
                code = currentRecipe.composeSnippet,
                language = "kotlin",
                appearanceSettings = state.appearanceSettings,
                onCopyClick = { code ->
                    coroutineScope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Compose snippet", code)))
                        state.eventSink(ShowcaseEvent.ShowMessage("Copied Compose recipe to clipboard"))
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("recipe-compose-snippet"),
            )
        }

        // Key Parameters Reference
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Key Parameters",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    currentRecipe.keyParameters.forEach { (name, explanation) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(0.38f),
                            )
                            Text(
                                text = explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(0.62f),
                            )
                        }
                    }
                }
            }
        }

        // Full Documentation Link
        OutlinedButton(
            onClick = { uriHandler.openUri(COMPOSE_HIGHLIGHT_DOCS_URL) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                painter = painterResource(DesignR.drawable.book_ribbon_24dp),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Full API Reference", style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@ThemePreviews
@Composable
private fun ShowcaseApiRecipesSheetPreview() {
    HiLightTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Box(modifier = Modifier.ambientRadialScrim(color = MaterialTheme.colorScheme.primary)) {
                ShowcaseApiRecipesSheetContent(
                    state =
                        ShowcaseState(
                            availableThemes = HiLightThemeRegistry.themes,
                            selectedThemeId = HiLightThemeRegistry.DEFAULT_DARK_ID,
                            activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault(HiLightThemeRegistry.DEFAULT_DARK_ID, true),
                            availableSamples = ShowcaseSamples.allSamples,
                            selectedSample = ShowcaseSamples.allSamples.first(),
                            streamingCode = "fun hello() = Unit",
                            isStreamingActive = false,
                            isApiRecipesSheetVisible = true,
                            selectedRecipeId = ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
                            eventSink = {},
                        ),
                    onDismiss = {},
                    onSelectRecipe = {},
                )
            }
        }
    }
}
