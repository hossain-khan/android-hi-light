package dev.hossain.hilight.feature.showcase

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.designsystem.R as DesignR

@Composable
internal fun ThemeGallerySection(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Bundled Theme Palette",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Theme Selector Chips
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.availableThemes.forEach { theme ->
                val isSelected = theme.id == state.selectedThemeId
                FilterChip(
                    selected = isSelected,
                    onClick = { state.eventSink(ShowcaseEvent.SelectTheme(theme.id)) },
                    leadingIcon = {
                        Icon(
                            painter =
                                painterResource(
                                    if (theme.isDark) {
                                        DesignR.drawable.dark_mode_24dp
                                    } else {
                                        DesignR.drawable.light_mode_24dp
                                    },
                                ),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                    label = {
                        Text(
                            text = theme.displayName,
                            style = MaterialTheme.typography.labelMedium,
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

        // Live CodeBlock with selected theme
        CodeBlock(
            code = state.selectedSample.code,
            language = state.selectedSample.language,
            appearanceSettings = state.appearanceSettings,
            highlightTheme = state.activeHighlightTheme,
            onHighlightComplete = {
                state.eventSink(ShowcaseEvent.RecordHighlightMetrics(it.timings.total.inWholeMilliseconds))
            },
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
