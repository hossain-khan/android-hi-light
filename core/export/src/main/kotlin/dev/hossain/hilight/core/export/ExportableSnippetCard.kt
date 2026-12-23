package dev.hossain.hilight.core.export

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.highlight.ui.LineConfig
import dev.hossain.highlight.ui.LineDecoration
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.MonospaceCodeStyle
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings

// Window control dot colors (macOS style)
private val DOT_RED = Color(0xFFFF5F56)
private val DOT_YELLOW = Color(0xFFFFBD2E)
private val DOT_GREEN = Color(0xFF27C93F)

/**
 * Calculates the natural layout width in [Dp] needed to comfortably display an entire code
 * snippet without horizontal clipping or scroll-view truncation.
 *
 * ### The Horizontal Cut-off Problem in Offscreen Image Exports
 * Under standard mobile Compose layout constraints, an export card placed inside a modal sheet
 * or dialog receives a bounded `maxWidth` matching the physical phone screen (~360dp–412dp).
 * Syntax-highlighting libraries (such as `compose-highlight`) render code inside a horizontally
 * scrollable container (`Modifier.horizontalScroll(scrollState)`). While this allows interactive
 * scrolling on-screen, Compose scroll views strictly clip child drawing commands to their parent's
 * layout viewport.
 *
 * When an offscreen capture tool (such as [androidx.compose.ui.graphics.layer.GraphicsLayer])
 * records the view, it only captures the visual viewport. Any code characters extending past the
 * right edge of the card are clipped and excluded from the resulting exported bitmap.
 *
 * ### The Natural Width Solution
 * This function calculates the unconstrained natural width of the card by:
 * 1. Finding the longest line among the lines visible under `config.lineRange`.
 * 2. Measuring its exact text width via Compose's [androidx.compose.ui.text.TextMeasurer].
 * 3. Providing a deterministic monospace font metric fallback (`fontSize * 0.62f * charCount`)
 *    for headless environments (like Robolectric unit tests) where native font rendering engines
 *    are unavailable and report 0px width.
 * 4. Summing all structural horizontal layout components:
 *    - Line number gutter width (scaled to the number of digits in the line count)
 *    - Code block internal padding (32dp)
 *    - Card frame border margins (16dp)
 *    - Outer gradient container padding (`config.paddingDp * 2`)
 * 5. Clamping the result between [minWidth] (default 360dp, ensuring small snippets like
 *    `val x = 1` retain aesthetic card proportions) and [maxWidth] (default 1200dp, preventing
 *    excessive memory allocation or `OutOfMemoryError` on corrupted or minified one-line files).
 *
 * @param code The snippet source code.
 * @param config Configuration specifying padding, line numbers, and optional `lineRange` crop
 *   (cropped lines drive the measured width and the clamped gutter digit count).
 * @param minWidth Minimum fallback width (default: 360.dp).
 * @param maxWidth Upper safety bound to prevent memory exhaustion on extreme inputs (default: 1200.dp).
 */
@Composable
fun rememberExportCardWidth(
    code: String,
    config: ExportConfig,
    minWidth: Dp = 360.dp,
    maxWidth: Dp = 1200.dp,
): Dp {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val fontSize = 13.sp
    val textStyle =
        remember(fontSize) {
            MonospaceCodeStyle.copy(fontSize = fontSize)
        }

    return remember(code, config.lineRange, config.showLineNumbers, config.paddingDp, density) {
        val visibleCode = visibleCodeForWidth(code = code, lineRange = config.lineRange)
        val lines = visibleCode.lines()
        val longestLine = lines.maxByOrNull { it.length } ?: ""
        val measuredWidthDp =
            with(density) {
                textMeasurer
                    .measure(longestLine, textStyle)
                    .size.width
                    .toDp()
            }
        // Fallback for headless environments: each monospace character is ~0.62 of font size
        // This ensures reliable sizing even in headless test environments (e.g. Robolectric)
        // where native font metrics may measure to 0.
        val charWidthDp = (fontSize.value * 0.62f).dp
        val estimatedTextWidthDp = (longestLine.length * charWidthDp.value).dp
        val textWidthDp = maxOf(measuredWidthDp, estimatedTextWidthDp)

        val lineCount = config.lineRange?.last?.coerceAtMost(code.count { it == '\n' } + 1) ?: lines.size
        val digits = lineCount.toString().length.coerceAtLeast(2)
        val lineNumberGutterDp =
            if (config.showLineNumbers) {
                // style.lineNumberWidth (digits * 9dp + 16dp) + 8dp gutter spacing
                (digits * 9 + 24).dp
            } else {
                0.dp
            }

        // CodeBlock internal padding (16dp start + 16dp end = 32dp)
        val codeBlockPaddingDp = 32.dp
        // Card edge safety margin
        val cardSafetyMarginDp = 16.dp
        // Outer gradient background padding (e.g. 24dp * 2 = 48dp)
        val outerPaddingDp = (config.paddingDp * 2).dp

        val naturalWidth = textWidthDp + lineNumberGutterDp + codeBlockPaddingDp + cardSafetyMarginDp + outerPaddingDp
        naturalWidth.coerceIn(minWidth, maxWidth)
    }
}

/**
 * A styled, self-contained snippet card inspired by Carbon and Ray.so.
 *
 * Designed to be captured into a bitmap via [androidx.compose.ui.graphics.layer.GraphicsLayer].
 */
@Composable
fun ExportableSnippetCard(
    code: String,
    language: String,
    title: String?,
    config: ExportConfig,
    modifier: Modifier = Modifier,
    prebuiltHighlight: AnnotatedString? = null,
    cardWidth: Dp? = null,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
) {
    val effectiveCardWidth = cardWidth ?: rememberExportCardWidth(code, config)
    val resolvedTheme =
        remember(config.themeId) {
            HiLightThemeRegistry.resolveOrDefault(config.themeId, isDark = true)
        }

    val effectiveAppearanceSettings =
        remember(config.showLineNumbers, appearanceSettings) {
            appearanceSettings.copy(
                showLineNumbers = config.showLineNumbers,
                fontSize = 13,
                softWrap = false,
            )
        }

    val lineConfig =
        remember(config.lineRange, config.highlightedLines) {
            if (config.lineRange == null && config.highlightedLines.isEmpty()) {
                LineConfig.Default
            } else {
                LineConfig.highlighted(
                    lines = config.highlightedLines,
                    lineRange = config.lineRange,
                    decoration = LineDecoration.Highlight,
                )
            }
        }

    val showContainer = config.showTitleBar
    val cardShape = RoundedCornerShape(16.dp)

    // Outer container (gradient or transparent)
    val outerModifier =
        if (config.background.isTransparent) {
            modifier.padding(config.paddingDp.dp)
        } else {
            modifier
                .background(
                    brush = config.background.brush,
                    shape = RoundedCornerShape(24.dp),
                ).padding(config.paddingDp.dp)
        }

    Box(
        modifier = outerModifier,
    ) {
        if (showContainer) {
            // Inner card with window frame and code
            Card(
                shape = cardShape,
                colors =
                    CardDefaults.cardColors(
                        containerColor = resolvedTheme.backgroundColor,
                    ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Window title bar
                    if (config.showTitleBar && (config.showWindowControls || (config.showTitle && !title.isNullOrBlank()))) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            // Left: Window dots
                            if (config.showWindowControls) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.align(Alignment.CenterStart),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(DOT_RED),
                                    )
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(DOT_YELLOW),
                                    )
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(DOT_GREEN),
                                    )
                                }
                            }

                            // Center: Perfectly centered Title
                            if (config.showTitle && !title.isNullOrBlank()) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        Modifier
                                            .align(Alignment.Center)
                                            .padding(horizontal = 48.dp),
                                )
                            }
                        }
                    }

                    // Syntax-highlighted code block seamlessly attached to the title bar
                    CodeBlock(
                        code = code,
                        language = language,
                        appearanceSettings = effectiveAppearanceSettings,
                        highlightTheme = resolvedTheme,
                        prebuiltHighlight = prebuiltHighlight,
                        shape =
                            if (config.showTitleBar) {
                                RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 0.dp,
                                    bottomStart = 16.dp,
                                    bottomEnd = 16.dp,
                                )
                            } else {
                                cardShape
                            },
                        showLanguage = config.showLanguage,
                        showCopyButton = false,
                        lineConfig = lineConfig,
                    )
                }
            }
        } else {
            // Containerless: CodeBlock sits directly on the canvas with smooth cardShape and drop shadow
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, cardShape, clip = false),
            ) {
                CodeBlock(
                    code = code,
                    language = language,
                    appearanceSettings = effectiveAppearanceSettings,
                    highlightTheme = resolvedTheme,
                    prebuiltHighlight = prebuiltHighlight,
                    shape = cardShape,
                    showLanguage = config.showLanguage,
                    showCopyButton = false,
                    lineConfig = lineConfig,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ExportableSnippetCardPreview() {
    HiLightTheme {
        ExportableSnippetCard(
            code = "fun main() {\n    println(\"Hello, World!\")\n}",
            language = "kotlin",
            title = "MainActivity.kt",
            config = ExportConfig(),
        )
    }
}
