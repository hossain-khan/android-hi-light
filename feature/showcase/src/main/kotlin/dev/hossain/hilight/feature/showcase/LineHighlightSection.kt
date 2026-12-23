package dev.hossain.hilight.feature.showcase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.highlight.ui.LineConfig
import dev.hossain.highlight.ui.LineDecoration
import dev.hossain.hilight.core.designsystem.theme.DiagnosticWarningDark
import dev.hossain.hilight.core.designsystem.theme.DiagnosticWarningLight
import dev.hossain.hilight.core.designsystem.theme.DiffAddedDark
import dev.hossain.hilight.core.designsystem.theme.DiffAddedLight
import dev.hossain.hilight.core.designsystem.theme.DiffRemovedDark
import dev.hossain.hilight.core.designsystem.theme.DiffRemovedLight
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.ComposeHighlightInfo
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.highlight.ui.isDarkSurface
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples

private val WINDOWED_HIGHLIGHTED_LINES = setOf(11, 13, 14)

private val WINDOWED_SAMPLE_CODE =
    """
    package dev.hossain.example

    /**
     * Multi-line block comment spanning above the cropped window.
     * Even when lineRange starts inside this comment, highlighting
     * stays accurate because the full source is tokenized first.
     */
    class UserRepository(private val api: UserApi) {
        private val cache = mutableMapOf<String, User>()

        suspend fun fetchUser(id: String): User? {
            cache[id]?.let { return it }
            val user = api.getUser(id) ?: return null
            cache[id] = user
            return user
        }

        fun invalidate(id: String) {
            cache.remove(id)
        }
    }
    """.trimIndent()

private val DIFF_SAMPLE_CODE =
    """
    data class RetryPolicy(
        val maxAttempts: Int = 3,
        val initialDelayMs: Long = 100L,
        val initialDelayMs: Long = 250L,
        val backoffMultiplier: Double = 2.0,
        val jitterEnabled: Boolean = true,
    )
    """.trimIndent()

private val DIAGNOSTICS_SAMPLE_CODE =
    """
    fun parsePort(raw: String): Int {
        val port = raw.toInt()
        if (port < 1024) {
            println("Privileged port selected")
        }
        return port
    }
    """.trimIndent()

@Composable
internal fun LineHighlightSection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    val numberedSettings =
        remember(state.appearanceSettings) {
            state.appearanceSettings.copy(showLineNumbers = true)
        }

    val isCodeSurfaceDark =
        remember(state.activeHighlightTheme) {
            state.activeHighlightTheme.backgroundColor
                .takeIf { it != Color.Unspecified }
                ?.isDarkSurface()
                ?: true
        }

    val windowedConfig =
        remember(state.isLineRangeCropped) {
            LineConfig.highlighted(
                lineRange = if (state.isLineRangeCropped) 6..17 else null,
                lines = WINDOWED_HIGHLIGHTED_LINES,
            )
        }

    val diffConfig =
        remember {
            LineConfig(
                startLine = 42,
                decorations =
                    mapOf(
                        44 to LineDecoration.Removed,
                        45 to LineDecoration.Added,
                        47 to LineDecoration.Added,
                    ),
            )
        }

    val diagnosticsConfig =
        remember {
            LineConfig(
                startLine = 10,
                decorations =
                    mapOf(
                        11 to LineDecoration.Error,
                        13 to LineDecoration.Warning,
                    ),
            )
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Line Config, Diff & Gutter",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Explanatory Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "New in compose-highlight ${ComposeHighlightInfo.VERSION}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        "Use LineConfig for lineRange windowing, custom startLine offsets, " +
                            "and per-line LineDecoration tints, plus gutterContent for custom markers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 1. Line Range Windowing + Uniform Highlight
        LineDemoHeader(
            title = "1. Line Range Windowing & Highlight",
            description =
                "Highlights the full source first so multi-line comments remain accurate, " +
                    "then slices to lineRange. Copy returns only the displayed lines.",
            trailing = {
                FilterChip(
                    selected = state.isLineRangeCropped,
                    onClick = { state.eventSink(ShowcaseEvent.ToggleLineRangeCrop) },
                    label = {
                        Text(
                            text = if (state.isLineRangeCropped) "Crop 6..17" else "Full Source",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
            },
        )
        CodeBlock(
            code = WINDOWED_SAMPLE_CODE,
            language = "kotlin",
            appearanceSettings = numberedSettings,
            highlightTheme = state.activeHighlightTheme,
            lineConfig = windowedConfig,
        )

        // 2. Diff Background Tints & Custom Start Line
        LineDemoHeader(
            title = "2. Diff Tints & Start Line Offset",
            description =
                "Combine startLine = 42 with LineDecoration.Added and LineDecoration.Removed " +
                    "to highlight code review snippets.",
        )
        CodeBlock(
            code = DIFF_SAMPLE_CODE,
            language = "kotlin",
            appearanceSettings = numberedSettings,
            highlightTheme = state.activeHighlightTheme,
            lineConfig = diffConfig,
        )

        // 3. Custom Gutter Slot: Diff Markers
        LineDemoHeader(
            title = "3. Custom Gutter Slot: Diff Markers (+/-)",
            description =
                "Supply gutterContent = { info -> ... } to render custom +/- indicators " +
                    "aligned with each highlighted line.",
        )
        CodeBlock(
            code = DIFF_SAMPLE_CODE,
            language = "kotlin",
            appearanceSettings = numberedSettings,
            highlightTheme = state.activeHighlightTheme,
            lineConfig = diffConfig,
            gutterContent = { info ->
                val (symbol, symbolColor, diffLabel) =
                    when (info.decoration) {
                        LineDecoration.Added -> {
                            Triple(
                                "+",
                                if (isCodeSurfaceDark) DiffAddedDark else DiffAddedLight,
                                "Added",
                            )
                        }

                        LineDecoration.Removed -> {
                            Triple(
                                "-",
                                if (isCodeSurfaceDark) DiffRemovedDark else DiffRemovedLight,
                                "Removed",
                            )
                        }

                        else -> {
                            Triple(" ", Color.Transparent, null)
                        }
                    }
                val diffDescription =
                    if (diffLabel != null) {
                        "$diffLabel on line ${info.lineNumber}"
                    } else {
                        "Line ${info.lineNumber}"
                    }
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = diffDescription },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = info.lineNumber.toString(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = LocalContentColor.current.copy(alpha = 0.55f),
                    )
                    Text(
                        text = symbol,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = symbolColor,
                        modifier = Modifier.width(10.dp),
                    )
                }
            },
        )

        // 4. Custom Gutter Slot: Diagnostics & Zero-Padded Numbers
        LineDemoHeader(
            title = "4. Custom Gutter Slot: Diagnostics & Zero-Padded Numbers",
            description =
                "Pairs LineDecoration.Error and LineDecoration.Warning with custom gutter markers " +
                    "and accessibility semantics.",
        )
        CodeBlock(
            code = DIAGNOSTICS_SAMPLE_CODE,
            language = "kotlin",
            appearanceSettings = numberedSettings,
            highlightTheme = state.activeHighlightTheme,
            lineConfig = diagnosticsConfig,
            gutterContent = { info ->
                val (markerSymbol, markerColor, severityLabel) =
                    when (info.decoration) {
                        LineDecoration.Error -> {
                            Triple(
                                "x",
                                if (isCodeSurfaceDark) DiffRemovedDark else DiffRemovedLight,
                                "Error",
                            )
                        }

                        LineDecoration.Warning -> {
                            Triple(
                                "!",
                                if (isCodeSurfaceDark) DiagnosticWarningDark else DiagnosticWarningLight,
                                "Warning",
                            )
                        }

                        else -> {
                            Triple("", null, null)
                        }
                    }
                val description =
                    if (severityLabel != null) {
                        "$severityLabel on line ${info.lineNumber}"
                    } else {
                        "Line ${info.lineNumber}"
                    }
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(modifier = Modifier.widthIn(min = 12.dp), contentAlignment = Alignment.Center) {
                        if (markerColor != null) {
                            Text(
                                text = markerSymbol,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = markerColor,
                            )
                        }
                    }
                    Text(
                        text = info.lineNumber.toString().padStart(2, '0'),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = markerColor ?: LocalContentColor.current.copy(alpha = 0.55f),
                    )
                }
            },
        )

        val saveSample =
            remember {
                ShowcaseSamples.kotlinSample.copy(
                    id = "line-config-user-repo",
                    title = "UserRepository (Line Highlight)",
                    code = WINDOWED_SAMPLE_CODE,
                    language = "kotlin",
                )
            }
        SampleActionsBar(
            sample = saveSample,
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = WINDOWED_SAMPLE_CODE,
                        language = "kotlin",
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(ShowcaseEvent.SaveToNotebook(saveSample))
            },
        )
    }
}

@Composable
private fun LineDemoHeader(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = if (trailing != null) 8.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trailing?.invoke()
        }
    }
}

@ThemePreviews
@Composable
private fun LineHighlightSectionPreview() {
    HiLightTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LineHighlightSection(
                state =
                    ShowcaseState(
                        selectedSection = ShowcaseSection.LINES,
                        availableThemes = HiLightThemeRegistry.themes,
                        selectedThemeId = HiLightThemeRegistry.DEFAULT_DARK_ID,
                        activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault(HiLightThemeRegistry.DEFAULT_DARK_ID, isDark = true),
                        availableSamples = ShowcaseSamples.allSamples,
                        selectedSample = ShowcaseSamples.kotlinSample,
                        appearanceSettings = AppearanceSettings.Default,
                        streamingCode = "",
                        isStreamingActive = false,
                        isLineRangeCropped = true,
                        eventSink = {},
                    ),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
