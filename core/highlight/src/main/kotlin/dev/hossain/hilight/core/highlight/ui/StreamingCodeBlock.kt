package dev.hossain.hilight.core.highlight.ui

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.highlight.engine.HighlightException
import dev.hossain.highlight.engine.HighlightResult
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.ui.CodeBlockStyle
import dev.hossain.highlight.ui.ExperimentalHighlightApi
import dev.hossain.highlight.ui.GutterLineInfo
import dev.hossain.highlight.ui.LineConfig
import dev.hossain.highlight.ui.LineNumberStyle
import dev.hossain.highlight.ui.LocalHighlightTheme
import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCode
import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCodeDefaults
import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.theme.MonospaceCodeStyle
import dev.hossain.hilight.core.designsystem.theme.resolveMonospaceFontFamily
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.model.AppearanceSettings
import kotlinx.coroutines.launch

/**
 * HiLight's streaming syntax-highlighted code block component.
 *
 * Wraps [StreamingSyntaxHighlightedCode] to provide:
 * 1. Debounced/throttled live syntax highlighting as tokens stream in.
 * 2. Integration with [AppearanceSettings].
 * 3. Degraded mode fallback if highlight engine fails.
 *
 * @param lineConfig Optional line windowing (`lineRange`), `startLine` offset, and per-line decorations.
 *   Applied on the engine-rendered path; degraded mode renders full source without decorations.
 * @param gutterContent Optional per-line gutter slot receiving [GutterLineInfo] on the engine-rendered path.
 */
@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalHighlightApi::class,
)
@Composable
fun StreamingCodeBlock(
    code: String,
    language: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    highlightTheme: HighlightTheme? = null,
    debounceMs: Long = StreamingSyntaxHighlightedCodeDefaults.DEBOUNCE_MS,
    triggerOnNewline: Boolean = true,
    minThrottleMs: Long = StreamingSyntaxHighlightedCodeDefaults.MIN_THROTTLE_MS,
    isDegradedOverride: Boolean = false,
    lineConfig: LineConfig = LineConfig.Default,
    gutterContent: (@Composable (GutterLineInfo) -> Unit)? = null,
    actions: (@Composable RowScope.(onCopy: () -> Unit) -> Unit)? = null,
    header: (@Composable (onCopy: () -> Unit) -> Unit)? = null,
    onCopyClick: ((String) -> Unit)? = null,
    onLanguageClick: (() -> Unit)? = null,
    onHighlightComplete: ((HighlightResult) -> Unit)? = null,
    onError: ((HighlightException) -> Unit)? = null,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var lastException by remember(language) { mutableStateOf<HighlightException?>(null) }
    var isNoticeDismissed by remember(language) { mutableStateOf(false) }

    val effectiveDegraded = isDegradedOverride || lastException != null
    val showLineNumbers = appearanceSettings.showLineNumbers
    val softWrap = appearanceSettings.softWrap
    val fontSize = appearanceSettings.fontSize.sp
    val lineHeight = (appearanceSettings.fontSize * 1.45f).sp
    val containerShape = MaterialTheme.shapes.medium
    val fontFamily =
        remember(appearanceSettings.monospaceFamily) {
            resolveMonospaceFontFamily(appearanceSettings.monospaceFamily)
        }

    val effectiveTextStyle =
        remember(fontSize, lineHeight, fontFamily) {
            MonospaceCodeStyle.copy(
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontFamily = fontFamily,
            )
        }

    val style =
        remember(effectiveTextStyle, containerShape, showLineNumbers) {
            CodeBlockStyle(
                shape = containerShape,
                padding = PaddingValues(16.dp),
                headerPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                textStyle = effectiveTextStyle,
                fallbackBackgroundColor = Color.Transparent,
                lineNumbers = if (showLineNumbers) LineNumberStyle.Default else null,
            )
        }

    val handleCopy: () -> Unit = {
        if (onCopyClick != null) {
            onCopyClick(code)
        } else {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("code", code)))
            }
        }
    }

    if (effectiveDegraded) {
        Surface(
            modifier = modifier.fillMaxWidth().testTag("streaming-code-block-degraded"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column {
                if (header != null) {
                    header(handleCopy)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(style.headerPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LanguageChip(language = language, onClick = onLanguageClick)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (lastException is HighlightException.Timeout) {
                                TextButton(onClick = { lastException = null }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Retry",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            if (actions != null) {
                                actions(this, handleCopy)
                            } else {
                                SyntaxHighlightedCodeDefaults
                                    .CopyButton(onClick = handleCopy)
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !isNoticeDismissed,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Syntax colors unavailable on this device.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { isNoticeDismissed = true },
                                modifier = Modifier.size(24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss notice",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                SelectionContainer {
                    val scrollModifier = if (softWrap) Modifier else Modifier.horizontalScroll(rememberScrollState())
                    Box(modifier = scrollModifier.padding(style.padding)) {
                        if (showLineNumbers) {
                            val lineCount = remember(code) { code.lines().size }
                            val lineNumbers = remember(lineCount) { (1..lineCount).joinToString("\n") }
                            Row {
                                Text(
                                    text = lineNumbers,
                                    style = effectiveTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.width(style.lineNumbers?.width ?: LineNumberStyle.Default.width),
                                    textAlign = TextAlign.End,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = code,
                                    style = effectiveTextStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        } else {
                            Text(
                                text = code,
                                style = effectiveTextStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val activeTheme = highlightTheme ?: LocalHighlightTheme.current
    val scrollState = rememberScrollState()

    if (header != null) {
        StreamingSyntaxHighlightedCode(
            code = code,
            language = language,
            modifier = modifier.fillMaxWidth(),
            theme = activeTheme,
            style = style,
            lineConfig = lineConfig,
            gutterContent = gutterContent,
            debounceMs = debounceMs,
            triggerOnNewline = triggerOnNewline,
            minThrottleMs = minThrottleMs,
            scrollState = scrollState,
            header = header,
            onCopyClick = onCopyClick,
            onHighlightComplete = onHighlightComplete,
            onError = { exception ->
                lastException = exception
                onError?.invoke(exception)
            },
        )
    } else {
        StreamingSyntaxHighlightedCode(
            code = code,
            language = language,
            modifier = modifier.fillMaxWidth(),
            theme = activeTheme,
            style = style,
            lineConfig = lineConfig,
            gutterContent = gutterContent,
            debounceMs = debounceMs,
            triggerOnNewline = triggerOnNewline,
            minThrottleMs = minThrottleMs,
            scrollState = scrollState,
            languageLabel = {
                LanguageChip(language = language, onClick = onLanguageClick)
            },
            actions =
                actions ?: { onCopy ->
                    SyntaxHighlightedCodeDefaults
                        .CopyButton(onClick = onCopy)
                },
            onCopyClick = onCopyClick,
            onHighlightComplete = onHighlightComplete,
            onError = { exception ->
                lastException = exception
                onError?.invoke(exception)
            },
        )
    }
}
