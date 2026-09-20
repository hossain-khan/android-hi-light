package dev.hossain.hilight.core.highlight.ui

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.highlight.engine.HighlightException
import dev.hossain.highlight.engine.HighlightResult
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.ui.CodeBlockStyle
import dev.hossain.highlight.ui.LocalHighlightTheme
import dev.hossain.highlight.ui.SyntaxHighlightedCode
import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.MonospaceCodeStyle
import dev.hossain.hilight.core.designsystem.theme.resolveMonospaceFontFamily
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.theme.isDarkTheme
import dev.hossain.hilight.core.model.AppearanceSettings
import kotlinx.coroutines.launch

/**
 * HiLight's primary syntax-highlighted code block component.
 *
 * Wraps [SyntaxHighlightedCode] to provide:
 * 1. Seamless integration with user [AppearanceSettings] (font size, monospace family, line numbers, soft wrap).
 * 2. An [AnnotatedString] override seam ([prebuiltHighlight]) enabling deterministic, instant screenshot tests.
 * 3. Graceful Degraded Mode (Decision D13): plain monospace text with a dismissible notice when
 *    the WebView engine or syntax colors are unavailable.
 *
 * @param code The source code to render.
 * @param language Language identifier for highlighting (e.g. "kotlin", "python").
 * @param modifier Optional modifier for the block surface.
 * @param appearanceSettings User appearance settings controlling font size, line numbers, and soft wrap. Defaults to [LocalAppearanceSettings.current].
 * @param prebuiltHighlight Optional pre-highlighted [AnnotatedString] used for screenshot tests and pre-computed highlights.
 * @param isDegradedOverride Forces degraded mode presentation (used for tests).
 * @param isLoadingOverride Forces loading state presentation (used for tests).
 * @param onCopyClick Optional callback when code is copied. If null, copies to clipboard automatically.
 * @param onLanguageClick Optional callback when the language header chip is tapped.
 * @param onHighlightComplete Optional callback reporting engine highlight duration and token count.
 * @param onError Optional callback reporting engine failures.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CodeBlock(
    code: String,
    language: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    highlightTheme: HighlightTheme? = null,
    prebuiltHighlight: AnnotatedString? = null,
    shape: Shape? = null,
    isDegradedOverride: Boolean = false,
    isLoadingOverride: Boolean = false,
    showLanguage: Boolean = true,
    showCopyButton: Boolean = true,
    isAutoDetected: Boolean = false,
    onCopyClick: ((String) -> Unit)? = null,
    onLanguageClick: (() -> Unit)? = null,
    onHighlightComplete: ((HighlightResult) -> Unit)? = null,
    onError: ((HighlightException) -> Unit)? = null,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isThemeDark =
        remember(highlightTheme, appearanceSettings, isSystemDark) {
            if (highlightTheme != null) {
                highlightTheme.isDarkTheme()
            } else {
                val themeId = if (isSystemDark) appearanceSettings.darkThemeId else appearanceSettings.lightThemeId
                HiLightThemeRegistry.resolveOrDefault(themeId, isSystemDark).isDarkTheme()
            }
        }

    HiLightTheme(darkTheme = isThemeDark, dynamicColor = false) {
        CodeBlockContent(
            code = code,
            language = language,
            modifier = modifier,
            appearanceSettings = appearanceSettings,
            highlightTheme = highlightTheme,
            prebuiltHighlight = prebuiltHighlight,
            shape = shape,
            isDegradedOverride = isDegradedOverride,
            isLoadingOverride = isLoadingOverride,
            showLanguage = showLanguage,
            showCopyButton = showCopyButton,
            isAutoDetected = isAutoDetected,
            onCopyClick = onCopyClick,
            onLanguageClick = onLanguageClick,
            onHighlightComplete = onHighlightComplete,
            onError = onError,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CodeBlockContent(
    code: String,
    language: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    highlightTheme: HighlightTheme? = null,
    prebuiltHighlight: AnnotatedString? = null,
    shape: Shape? = null,
    isDegradedOverride: Boolean = false,
    isLoadingOverride: Boolean = false,
    showLanguage: Boolean = true,
    showCopyButton: Boolean = true,
    isAutoDetected: Boolean = false,
    onCopyClick: ((String) -> Unit)? = null,
    onLanguageClick: (() -> Unit)? = null,
    onHighlightComplete: ((HighlightResult) -> Unit)? = null,
    onError: ((HighlightException) -> Unit)? = null,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var lastException by remember { mutableStateOf<HighlightException?>(null) }
    var isNoticeDismissed by remember { mutableStateOf(false) }
    var retryCount by remember { mutableIntStateOf(0) }

    val effectiveDegraded = isDegradedOverride || lastException != null
    val showLineNumbers = appearanceSettings.showLineNumbers
    val softWrap = appearanceSettings.softWrap
    val fontSize = appearanceSettings.fontSize.sp
    val lineHeight = (appearanceSettings.fontSize * 1.45f).sp
    val containerShape = shape ?: MaterialTheme.shapes.medium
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
        remember(effectiveTextStyle, containerShape) {
            CodeBlockStyle(
                shape = containerShape,
                padding = PaddingValues(16.dp),
                headerPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                textStyle = effectiveTextStyle,
                fallbackBackgroundColor = Color.Transparent,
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

    // Screenshot testing or pre-built highlight seam
    if (prebuiltHighlight != null && !effectiveDegraded && !isLoadingOverride) {
        StaticCodeBlock(
            code = code,
            language = language,
            content = prebuiltHighlight,
            showLineNumbers = showLineNumbers,
            softWrap = softWrap,
            showLanguage = showLanguage,
            showCopyButton = showCopyButton,
            isAutoDetected = isAutoDetected,
            style = style,
            onCopyClick = handleCopy,
            onLanguageClick = onLanguageClick,
            modifier = modifier,
        )
        return
    }

    // Loading override for testing
    if (isLoadingOverride) {
        Surface(
            modifier = modifier.fillMaxWidth().testTag("code-block-loading"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(modifier = Modifier.padding(style.padding)) {
                if (showLanguage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LanguageChip(language = language, onClick = onLanguageClick)
                            if (isAutoDetected) {
                                AutoDetectedBadge()
                            }
                        }
                        CircularWavyProgressIndicator(modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.size(16.dp))
                }
                Text(
                    text = code,
                    style = effectiveTextStyle,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                )
            }
        }
        return
    }

    // Degraded mode presentation (Decision D13)
    if (effectiveDegraded) {
        Surface(
            modifier = modifier.fillMaxWidth().testTag("code-block-degraded"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column {
                // Header
                if (showLanguage || showCopyButton) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(style.headerPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showLanguage) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                LanguageChip(language = language, onClick = onLanguageClick)
                                if (isAutoDetected) {
                                    AutoDetectedBadge()
                                }
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (lastException is HighlightException.Timeout) {
                                TextButton(onClick = {
                                    lastException = null
                                    retryCount++
                                }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Retry")
                                }
                            }
                            if (showCopyButton) {
                                SyntaxHighlightedCodeDefaults.CopyButton(onClick = handleCopy)
                            }
                        }
                    }
                }

                // Dismissible degraded notice
                AnimatedVisibility(
                    visible = !isNoticeDismissed,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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

                // Plain monospace code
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
                                    modifier = Modifier.width(style.lineNumberWidth),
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

    val languageLabel: (@Composable () -> Unit)? =
        if (showLanguage) {
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LanguageChip(language = language, onClick = onLanguageClick)
                    if (isAutoDetected) {
                        AutoDetectedBadge()
                    }
                }
            }
        } else {
            null
        }

    val copyButton: (@Composable ((() -> Unit) -> Unit))? =
        if (showCopyButton) {
            { onClick ->
                SyntaxHighlightedCodeDefaults.CopyButton(onClick = onClick)
            }
        } else {
            null
        }

    // Live library-backed syntax highlighted code
    val scrollState = rememberScrollState()
    SyntaxHighlightedCode(
        code = code,
        language = language,
        modifier = modifier.fillMaxWidth(),
        theme = highlightTheme ?: LocalHighlightTheme.current,
        style = style,
        showLineNumbers = showLineNumbers,
        scrollState = scrollState,
        languageLabel = languageLabel,
        copyButton = copyButton,
        onCopyClick = onCopyClick,
        onHighlightComplete = onHighlightComplete,
        onError = { exception ->
            lastException = exception
            onError?.invoke(exception)
        },
    )
}

/**
 * Renders static code with full styling, header, line numbers, and copy button.
 * Used for the screenshot test seam and pre-computed highlights.
 */
@Composable
private fun StaticCodeBlock(
    code: String,
    language: String,
    content: AnnotatedString,
    showLineNumbers: Boolean,
    softWrap: Boolean,
    showLanguage: Boolean,
    showCopyButton: Boolean,
    isAutoDetected: Boolean = false,
    style: CodeBlockStyle,
    onCopyClick: () -> Unit,
    onLanguageClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("code-block-static"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column {
            if (showLanguage || showCopyButton) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(style.headerPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showLanguage) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LanguageChip(language = language, onClick = onLanguageClick)
                            if (isAutoDetected) {
                                AutoDetectedBadge()
                            }
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (showCopyButton) {
                        SyntaxHighlightedCodeDefaults.CopyButton(onClick = onCopyClick)
                    }
                }
            }

            SelectionContainer {
                val scrollModifier = if (softWrap) Modifier else Modifier.horizontalScroll(rememberScrollState())
                Box(modifier = scrollModifier.padding(style.padding)) {
                    if (showLineNumbers) {
                        val lineCount = remember(content.text) { content.text.lines().size }
                        val lineNumbers = remember(lineCount) { (1..lineCount).joinToString("\n") }
                        Row {
                            Text(
                                text = lineNumbers,
                                style = style.textStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.width(style.lineNumberWidth),
                                textAlign = TextAlign.End,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = content,
                                style = style.textStyle,
                            )
                        }
                    } else {
                        Text(
                            text = content,
                            style = style.textStyle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoDetectedBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Text(
            text = "Auto-detected",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
