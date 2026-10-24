package dev.hossain.hilight.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.designsystem.R
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews

@Composable
fun SnippetCard(
    title: String,
    language: String,
    updatedAtFormatted: String,
    modifier: Modifier = Modifier,
    tags: List<String> = emptyList(),
    isSaved: Boolean = false,
    sourceLabel: String? = null,
    onClick: (() -> Unit)? = null,
    onSaveClick: (() -> Unit)? = null,
    onRecentClick: (() -> Unit)? = null,
    codePreview: (@Composable () -> Unit)? = null,
) {
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
        shape = MaterialTheme.shapes.large,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        border =
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        val glowColor = languageThemeColor(language, MaterialTheme.colorScheme)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .ambientRadialScrim(
                        color = glowColor,
                    ).padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    if (language.isNotBlank()) {
                        LanguageChip(language = language)
                    }
                    if (!sourceLabel.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (!isSaved) {
                        Surface(
                            onClick = onRecentClick ?: {},
                            enabled = onRecentClick != null,
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "Recent",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                if (onRecentClick != null) {
                                    Icon(
                                        painter = painterResource(R.drawable.info_24dp),
                                        contentDescription = "Recents auto-clear after 50 items. Tap for info.",
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (onSaveClick != null) {
                    IconButton(
                        onClick = onSaveClick,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            painter =
                                painterResource(
                                    if (isSaved) R.drawable.bookmark_24dp else R.drawable.bookmark_border_24dp,
                                ),
                            contentDescription = if (isSaved) "Saved in notebook" else "Save to notebook (keep permanently)",
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (codePreview != null) {
                Spacer(modifier = Modifier.height(12.dp))
                codePreview()
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (tags.isNotEmpty()) {
                    TagChipRow(
                        tags = tags,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (updatedAtFormatted.isNotBlank()) {
                    Text(
                        text = updatedAtFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun SnippetCardPreview() {
    HiLightTheme(dynamicColor = false) {
        Surface {
            SnippetCard(
                title = "Database Migration Spec",
                language = "kotlin",
                updatedAtFormatted = "2h ago",
                tags = listOf("android", "room", "sqlite"),
                isSaved = true,
                onSaveClick = {},
                onClick = {},
                modifier = Modifier.padding(16.dp),
                codePreview = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text =
                                "val MIGRATION_1_2 = object : Migration(1, 2) {\n" +
                                    "  override fun migrate(db: SupportSQLiteDatabase) {}\n}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                },
            )
        }
    }
}
