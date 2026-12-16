package dev.hossain.hilight.core.designsystem.component

import android.content.ClipData
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.hilight.core.designsystem.R
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import kotlinx.coroutines.launch

/**
 * Modal bottom sheet presenting code execution results from the code playground gateway.
 *
 * @param language The programming language of the executed snippet.
 * @param result The execution outcome, or `null` if currently loading.
 * @param isLoading Whether code is actively compiling/running.
 * @param onRerun Callback to trigger execution again.
 * @param onDismiss Request to close the bottom sheet.
 * @param loadingMessage Informative status text displayed during code execution.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundOutputBottomSheet(
    language: String,
    result: PlaygroundExecutionResult?,
    isLoading: Boolean,
    onRerun: (bypassCache: Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    loadingMessage: String = "Running code...",
    attributionNotice: String? = null,
    upstreamUrl: String? = null,
    onOpenInEditor: (() -> Unit)? = null,
    onFixWithAi: ((diagnostic: String) -> Unit)? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.imePadding(),
    ) {
        PlaygroundOutputContent(
            language = language,
            result = result,
            isLoading = isLoading,
            onRerun = onRerun,
            onDismiss = onDismiss,
            loadingMessage = loadingMessage,
            attributionNotice = attributionNotice,
            upstreamUrl = upstreamUrl,
            onOpenInEditor = onOpenInEditor,
            onFixWithAi = onFixWithAi,
        )
    }
}

/**
 * Inner content layout for [PlaygroundOutputBottomSheet], suitable for direct testing and previews.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlaygroundOutputContent(
    language: String,
    result: PlaygroundExecutionResult?,
    isLoading: Boolean,
    onRerun: (bypassCache: Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    loadingMessage: String = "Running code...",
    attributionNotice: String? = null,
    upstreamUrl: String? = null,
    onOpenInEditor: (() -> Unit)? = null,
    onFixWithAi: ((diagnostic: String) -> Unit)? = null,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copiedToClipboard by remember { mutableStateOf(false) }

    LaunchedEffect(result) {
        copiedToClipboard = false
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
    ) {
        // Header: Title, Language Chip, Cache Tag, Close Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Output",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = languageDisplayName(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                if (result is PlaygroundExecutionResult.Success && result.isCached) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = "⚡ Cached",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Output",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Body: Loading vs Results
        Crossfade(
            targetState = isLoading,
            label = "PlaygroundOutputCrossfade",
        ) { loading ->
            if (loading) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = loadingMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else if (result != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (result) {
                        is PlaygroundExecutionResult.Success -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Completed successfully",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }

                                val runtimeInfo =
                                    buildString {
                                        result.version?.let { append("$it • ") }
                                        append("${result.executionTimeMs}ms")
                                    }
                                Text(
                                    text = runtimeInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            TerminalConsole(
                                text = result.output,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                textColor = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            )
                        }

                        is PlaygroundExecutionResult.CompilationError -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.warning_24dp),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Compilation / Runtime Error",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            TerminalConsole(
                                text = result.diagnostic,
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                                textColor = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                            )
                        }

                        is PlaygroundExecutionResult.NetworkError -> {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.warning_24dp),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Text(
                                        text = result.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { onRerun(true) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Re-run")
                        }

                        val textToCopy =
                            when (result) {
                                is PlaygroundExecutionResult.Success -> result.output
                                is PlaygroundExecutionResult.CompilationError -> result.diagnostic
                                is PlaygroundExecutionResult.NetworkError -> result.message
                            }

                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("output", textToCopy)))
                                    copiedToClipboard = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            if (copiedToClipboard) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.content_copy_24dp),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copiedToClipboard) "Copied!" else "Copy Output")
                        }
                    }

                    if (result is PlaygroundExecutionResult.CompilationError &&
                        (onFixWithAi != null || onOpenInEditor != null)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (onFixWithAi != null) {
                                FilledTonalButton(
                                    onClick = { onFixWithAi(result.diagnostic) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.chatbot_24dp),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Fix with AI")
                                }
                            }
                            if (onOpenInEditor != null) {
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
                                    Text("Open in Editor")
                                }
                            }
                        }
                    }

                    if (!attributionNotice.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = attributionNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (!upstreamUrl.isNullOrBlank()) {
                                val uriHandler = LocalUriHandler.current
                                TextButton(
                                    onClick = {
                                        uriHandler.openUriSafely(upstreamUrl)
                                    },
                                ) {
                                    Text("Playground", style = MaterialTheme.typography.labelMedium)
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
private fun TerminalConsole(
    text: String,
    containerColor: Color,
    borderColor: Color,
    textColor: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth().heightIn(min = 120.dp, max = 260.dp),
    ) {
        val verticalScroll = rememberScrollState()
        val horizontalScroll = rememberScrollState()

        SelectionContainer {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(verticalScroll)
                        .horizontalScroll(horizontalScroll)
                        .padding(14.dp),
            ) {
                Text(
                    text = text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    color = textColor,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PlaygroundOutputBottomSheetLoadingPreview() {
    HiLightTheme {
        Surface {
            PlaygroundOutputContent(
                language = "kotlin",
                result = null,
                isLoading = true,
                onRerun = {},
                onDismiss = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PlaygroundOutputBottomSheetSuccessPreview() {
    HiLightTheme {
        Surface {
            PlaygroundOutputContent(
                language = "kotlin",
                result =
                    PlaygroundExecutionResult.Success(
                        output = "Result: 42\nHello from Edge Playground!",
                        isCached = true,
                        executionTimeMs = 18,
                        version = "2.4.0",
                    ),
                isLoading = false,
                onRerun = {},
                onDismiss = {},
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PlaygroundOutputBottomSheetErrorPreview() {
    HiLightTheme {
        Surface {
            PlaygroundOutputContent(
                language = "rust",
                result =
                    PlaygroundExecutionResult.CompilationError(
                        diagnostic =
                            "error[E0425]: cannot find value `x` in this scope\n" +
                                " --> src/main.rs:2:20\n" +
                                "  |\n" +
                                "2 |     println!(\"{}\", x);\n" +
                                "  |                    ^ not found in this scope",
                        isCached = false,
                        executionTimeMs = 120,
                    ),
                isLoading = false,
                onRerun = {},
                onDismiss = {},
            )
        }
    }
}
