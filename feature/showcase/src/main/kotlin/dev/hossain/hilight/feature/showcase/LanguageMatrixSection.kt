package dev.hossain.hilight.feature.showcase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.ui.CodeBlock

@Composable
internal fun LanguageMatrixSection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Language Explorer",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Language Filter Chips
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.availableSamples.forEach { sample ->
                val isSelected = sample.id == state.selectedSample.id
                FilterChip(
                    selected = isSelected,
                    onClick = { state.eventSink(ShowcaseEvent.SelectSample(sample.id)) },
                    label = {
                        Text(
                            text = sample.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                )
            }
        }

        // Sample Description Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = state.selectedSample.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = state.selectedSample.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Live CodeBlock
        CodeBlock(
            code = state.selectedSample.code,
            language = state.selectedSample.language,
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
            onHighlightComplete = {
                state.eventSink(ShowcaseEvent.RecordHighlightMetrics(it.timings.total.inWholeMilliseconds))
            },
        )

        // Metrics Card
        MetricsSummaryCard(
            parseDurationMs = state.parseDurationMs,
            lineCount =
                state.selectedSample.code
                    .lines()
                    .size,
            charCount = state.selectedSample.code.length,
        )

        // Action Buttons Row
        SampleActionsBar(
            sample = state.selectedSample,
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = state.selectedSample.code,
                        language = state.selectedSample.language,
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(ShowcaseEvent.SaveToNotebook(state.selectedSample))
            },
        )
    }
}

@Composable
internal fun MetricsSummaryCard(
    parseDurationMs: Long?,
    lineCount: Int,
    charCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetricItem(
                label = "Parse Time",
                value = parseDurationMs?.let { "${it}ms" } ?: "< 25ms",
            )
            MetricItem(
                label = "Lines",
                value = "$lineCount",
            )
            MetricItem(
                label = "Chars",
                value = "$charCount",
            )
            MetricItem(
                label = "Engine",
                value = "Warmed",
            )
        }
    }
}

@Composable
internal fun MetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
