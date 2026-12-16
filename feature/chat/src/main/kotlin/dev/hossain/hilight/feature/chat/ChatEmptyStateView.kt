package dev.hossain.hilight.feature.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.designsystem.component.TopicEmblem
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.component.languageThemeColor
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.designsystem.R as DesignR

private data class ContextualQuickAction(
    val label: String,
    val prompt: String,
)

private val CONTEXTUAL_QUICK_ACTIONS =
    listOf(
        ContextualQuickAction(
            label = "Explain this code",
            prompt = "Explain what this code does step by step, highlighting key concepts.",
        ),
        ContextualQuickAction(
            label = "Find bugs & edge cases",
            prompt = "Review this code for potential bugs, edge cases, or subtle issues.",
        ),
        ContextualQuickAction(
            label = "Optimize & refactor",
            prompt = "Suggest ways to optimize or refactor this code to be cleaner and more idiomatic.",
        ),
        ContextualQuickAction(
            label = "Write unit tests",
            prompt = "Write comprehensive unit tests for this code.",
        ),
        ContextualQuickAction(
            label = "Convert language",
            prompt = "Convert this code into another popular language idiomatically and explain key differences.",
        ),
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EmptyStateView(
    selectedLanguage: String?,
    onSuggestionClicked: (prompt: String, language: String?) -> Unit,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    attachedContext: AttachedCodeContext? = null,
    onDismissContext: () -> Unit = {},
    onQuickActionClicked: (actionLabel: String, prompt: String) -> Unit = { _, _ -> },
) {
    val suggestions =
        remember(selectedLanguage) {
            if (selectedLanguage != null) {
                SUGGESTED_PROMPTS_BY_LANGUAGE[selectedLanguage.lowercase()]
                    ?: CURATED_GENERAL_PROMPTS
            } else {
                CURATED_GENERAL_PROMPTS
            }
        }

    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (attachedContext != null) {
            AttachedCodeContextCard(
                context = attachedContext,
                appearanceSettings = appearanceSettings,
                onDismiss = onDismissContext,
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(DesignR.drawable.lightbulb_24dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CONTEXTUAL_QUICK_ACTIONS.forEach { action ->
                    AssistChip(
                        onClick = { onQuickActionClicked(action.label, action.prompt) },
                        label = {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                    )
                }
            }
        } else {
            val cardGlowColor =
                selectedLanguage?.let {
                    languageThemeColor(it, MaterialTheme.colorScheme)
                } ?: MaterialTheme.colorScheme.tertiary

            OutlinedCard(
                shape = RoundedCornerShape(20.dp),
                colors =
                    CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .ambientRadialScrim(cardGlowColor)
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Ask a Programming Question",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text =
                            "Chat with AI to explore syntax, solve coding challenges, " +
                                "or generate code snippets you can save directly to your notebook. " +
                                "Always review and verify generated code before running.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(DesignR.drawable.lightbulb_24dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Suggested Questions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                suggestions.forEach { suggestion ->
                    SuggestedQuestionCard(
                        suggestion = suggestion,
                        onClick = { onSuggestionClicked(suggestion.question, suggestion.language) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun AttachedCodeContextCard(
    context: AttachedCodeContext,
    appearanceSettings: AppearanceSettings,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val glowColor =
        context.language?.let { languageThemeColor(it, MaterialTheme.colorScheme) }
            ?: MaterialTheme.colorScheme.primary

    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .ambientRadialScrim(glowColor)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (context.language != null) {
                    TopicEmblem(language = context.language)
                    Spacer(Modifier.width(8.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = context.title ?: "Attached Code",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val lineLabel = if (context.lineCount == 1) "1 line" else "${context.lineCount} lines"
                    val subtitle =
                        if (context.isTruncated) {
                            "$lineLabel • Trimmed to fit AI context"
                        } else {
                            "$lineLabel attached"
                        }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove attached code",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                val previewCode =
                    remember(context.code) {
                        context.code
                            .lines()
                            .take(25)
                            .joinToString("\n")
                    }
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                ) {
                    CodeBlock(
                        code = previewCode,
                        language = context.language ?: "plaintext",
                        appearanceSettings = appearanceSettings,
                        showLanguage = false,
                        showCopyButton = false,
                        header = {},
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pick a quick action or ask a question below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { isExpanded = !isExpanded }) {
                    Text(if (isExpanded) "Hide code" else "Preview")
                }
            }
        }
    }
}

@Composable
internal fun SuggestedQuestionCard(
    suggestion: SuggestedPrompt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TopicEmblem(language = suggestion.language)
            Text(
                text = suggestion.question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun AttachedCodeContextPreview() {
    HiLightTheme(dynamicColor = false) {
        Surface {
            EmptyStateView(
                selectedLanguage = "kotlin",
                attachedContext =
                    AttachedCodeContext(
                        title = "is prime",
                        code = "fun isPrime(n: Int): Boolean = n > 1 && (2 until n).none { n % it == 0 }",
                        language = "kotlin",
                        lineCount = 1,
                    ),
                onSuggestionClicked = { _, _ -> },
            )
        }
    }
}
