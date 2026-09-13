package dev.hossain.hilight.core.export

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.designsystem.theme.MonospaceCodeStyle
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
 * 1. Finding the longest line in the snippet.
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
 * @param config Configuration specifying padding and line numbers.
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

    return remember(code, config.showLineNumbers, config.paddingDp, density) {
        val lines = code.lines()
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

        val lineCount = lines.size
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
            HiLightThemeRegistry.resolve(config.themeId)
        }

    val effectiveAppearanceSettings =
        remember(config.showLineNumbers, appearanceSettings) {
            appearanceSettings.copy(
                showLineNumbers = config.showLineNumbers,
                fontSize = 13,
                softWrap = false,
            )
        }

    val showContainer = config.showTitleBar || config.showWatermark

    // Outer gradient container
    Box(
        modifier =
            modifier
                .background(
                    brush = config.background.brush,
                    shape = RoundedCornerShape(20.dp),
                ).padding(config.paddingDp.dp),
    ) {
        if (showContainer) {
            // Inner card with window frame and code
            Card(
                shape = RoundedCornerShape(12.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = Color(0xFF1E1E2E),
                    ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Window title bar
                    if (config.showTitleBar && (config.showWindowControls || (config.showTitle && !title.isNullOrBlank()))) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            // Left: Window dots
                            if (config.showWindowControls) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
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
                            } else {
                                Spacer(Modifier.width(10.dp))
                            }

                            // Center: Title
                            if (config.showTitle && !title.isNullOrBlank()) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                            } else {
                                Spacer(Modifier.width(10.dp))
                            }

                            Spacer(Modifier.width(10.dp))
                        }

                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.08f),
                            thickness = 1.dp,
                        )
                    }

                    // Syntax-highlighted code block
                    Box(
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        CodeBlock(
                            code = code,
                            language = language,
                            appearanceSettings = effectiveAppearanceSettings,
                            highlightTheme = resolvedTheme,
                            prebuiltHighlight = prebuiltHighlight,
                            showLanguage = config.showLanguage,
                            showCopyButton = config.showCopyButton,
                        )
                    }

                    // Watermark footer
                    if (config.showWatermark) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Snippet • compose-highlight",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontFamily = FontFamily.Monospace,
                                color = Color.White.copy(alpha = 0.35f),
                            )
                        }
                    }
                }
            }
        } else {
            // Containerless: CodeBlock sits directly on the gradient canvas
            CodeBlock(
                code = code,
                language = language,
                appearanceSettings = effectiveAppearanceSettings,
                highlightTheme = resolvedTheme,
                prebuiltHighlight = prebuiltHighlight,
                showLanguage = config.showLanguage,
                showCopyButton = config.showCopyButton,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@dev.hossain.hilight.core.designsystem.theme.ThemePreviews
@Composable
private fun ExportableSnippetCardPreview() {
    dev.hossain.hilight.core.designsystem.theme.HiLightTheme {
        ExportableSnippetCard(
            code = "fun main() {\n    println(\"Hello, World!\")\n}",
            language = "kotlin",
            title = "MainActivity.kt",
            config = ExportConfig(),
        )
    }
}
