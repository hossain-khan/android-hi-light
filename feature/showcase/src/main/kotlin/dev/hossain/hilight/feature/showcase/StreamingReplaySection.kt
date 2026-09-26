package dev.hossain.hilight.feature.showcase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.ui.StreamingCodeBlock
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StreamingReplaySection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    val fullTargetCode = remember { ShowcaseSamples.streamingSample }
    val progressFraction =
        if (fullTargetCode.isEmpty()) 0f else (state.streamingCode.length.toFloat() / fullTargetCode.length).coerceIn(0f, 1f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Streaming Syntax Highlighting",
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
                    text = "Live Token-by-Token Streaming",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        "Demonstrates StreamingSyntaxHighlightedCode debouncing tokens " +
                            "as they stream in from an LLM response or network stream.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Streaming Controls Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { state.eventSink(ShowcaseEvent.ToggleStreaming) },
                        ) {
                            Text(
                                text =
                                    if (state.isStreamingActive) {
                                        "Pause"
                                    } else if (progressFraction >= 1f) {
                                        "Replay"
                                    } else {
                                        "Play Stream"
                                    },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }

                        IconButton(
                            onClick = { state.eventSink(ShowcaseEvent.ResetStreaming) },
                            enabled = state.streamingCode.isNotEmpty(),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Stream",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Speed Multiplier Chips
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1.0f, 2.0f, 5.0f).forEach { speed ->
                            FilterChip(
                                selected = state.streamingSpeedMultiplier == speed,
                                onClick = { state.eventSink(ShowcaseEvent.SetStreamingSpeed(speed)) },
                                label = {
                                    Text(
                                        text = "${speed.toInt()}x",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }

                // Progress Indicator
                if (state.isStreamingActive) {
                    LinearWavyProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text =
                            when {
                                state.isStreamingActive -> "Streaming... (${(progressFraction * 100).toInt()}%)"
                                progressFraction >= 1f -> "Stream completed"
                                state.streamingCode.isEmpty() -> "Ready to stream"
                                else -> "Paused (${(progressFraction * 100).toInt()}%)"
                            },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${state.streamingCode.length} / ${fullTargetCode.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Live StreamingCodeBlock
        val displayCode =
            if (state.streamingCode.isEmpty()) {
                "# Press 'Play Stream' above to start token simulation"
            } else {
                state.streamingCode
            }
        StreamingCodeBlock(
            code = displayCode,
            language = "python",
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
        )

        // Action Buttons Row
        SampleActionsBar(
            sample =
                ShowcaseSamples.pythonSample.copy(
                    title = "Streaming Python Pipeline",
                    code = fullTargetCode,
                ),
            onOpenInEditor = {
                state.eventSink(
                    ShowcaseEvent.OpenInEditor(
                        code = fullTargetCode,
                        language = "python",
                    ),
                )
            },
            onSaveToNotebook = {
                state.eventSink(
                    ShowcaseEvent.SaveToNotebook(
                        ShowcaseSamples.pythonSample.copy(
                            title = "Streaming Python Pipeline",
                            code = fullTargetCode,
                        ),
                    ),
                )
            },
        )
    }
}
