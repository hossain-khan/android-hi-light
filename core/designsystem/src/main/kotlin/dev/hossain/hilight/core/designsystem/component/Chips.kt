package dev.hossain.hilight.core.designsystem.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews

@Composable
fun LanguageChip(
    language: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (language.isBlank()) return

    val content = @Composable {
        Text(
            text = language.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }

    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            onClick = onClick,
        ) {
            content()
        }
    } else {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            content()
        }
    }
}

@Composable
fun TagChip(
    tag: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val content = @Composable {
        Text(
            text = "#${tag.trimStart('#')}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }

    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            onClick = onClick,
        ) {
            content()
        }
    } else {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            content()
        }
    }
}

@Composable
fun TagChipRow(
    tags: List<String>,
    modifier: Modifier = Modifier,
    onTagClick: ((String) -> Unit)? = null,
) {
    if (tags.isEmpty()) return

    Row(
        modifier =
            modifier
                .clipToBounds()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tags.forEach { tag ->
            TagChip(
                tag = tag,
                onClick = onTagClick?.let { { it(tag) } },
            )
        }
    }
}

/**
 * Resolves a compact monogram for a language or topic (e.g., "Kt" for Kotlin, "TS" for TypeScript).
 */
fun languageMonogram(language: String): String =
    when (language.lowercase()) {
        "kotlin", "kt" -> "Kt"
        "typescript", "ts" -> "TS"
        "javascript", "js" -> "JS"
        "python", "py" -> "Py"
        "rust", "rs" -> "Rs"
        "swift", "sw" -> "Sw"
        "go", "golang" -> "Go"
        "sql" -> "SQL"
        "json" -> "JSON"
        "java" -> "Java"
        "c++", "cpp" -> "C++"
        "c#" -> "C#"
        "html" -> "HTML"
        "css" -> "CSS"
        "bash", "sh" -> "Bash"
        else -> language.take(2).replaceFirstChar { it.uppercase() }
    }

/**
 * Resolves a friendly display name for a language or topic.
 */
fun languageDisplayName(language: String): String =
    when (language.lowercase()) {
        "kotlin", "kt" -> "Kotlin"
        "typescript", "ts" -> "TypeScript"
        "javascript", "js" -> "JavaScript"
        "python", "py" -> "Python"
        "rust", "rs" -> "Rust"
        "swift", "sw" -> "Swift"
        "go", "golang" -> "Go"
        "sql" -> "SQL"
        "json" -> "JSON"
        "java" -> "Java"
        "c++", "cpp" -> "C++"
        "c#" -> "C#"
        "html" -> "HTML"
        "css" -> "CSS"
        "bash", "sh" -> "Bash"
        else -> language.replaceFirstChar { it.uppercase() }
    }

/**
 * Resolves a semantic theme color for a programming language to support
 * contextual badge tinting, card lighting, and atmospheric radial scrims.
 */
fun languageThemeColor(
    language: String?,
    colorScheme: ColorScheme,
): Color =
    when (language?.lowercase()?.trim()) {
        "kotlin", "kt" -> colorScheme.primary
        "typescript", "ts", "javascript", "js" -> colorScheme.secondary
        "go", "golang" -> colorScheme.tertiary
        "python", "py" -> colorScheme.primary
        "rust", "rs" -> colorScheme.error
        "swift", "sw" -> colorScheme.secondary
        "sql" -> colorScheme.tertiary
        "json" -> colorScheme.secondary
        "html", "css" -> colorScheme.tertiary
        else -> colorScheme.primary
    }

/**
 * Expressive emblem badge showcasing language monogram and label with theme-adaptive tinting.
 */
@Composable
fun TopicEmblem(
    language: String,
    modifier: Modifier = Modifier,
    monogram: String = languageMonogram(language),
    displayName: String = languageDisplayName(language),
    showLabel: Boolean = true,
) {
    val tintColor = languageThemeColor(language, MaterialTheme.colorScheme)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape =
                androidx.compose.foundation.shape
                    .RoundedCornerShape(6.dp),
            color = tintColor.copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(1.dp, tintColor.copy(alpha = 0.45f)),
        ) {
            Text(
                text = monogram,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = tintColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        if (showLabel) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tintColor,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ChipsPreview() {
    HiLightTheme(dynamicColor = false) {
        Surface {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LanguageChip(language = "kotlin")
                    TagChip(tag = "android")
                    TagChipRow(tags = listOf("room", "compose", "metro"))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TopicEmblem(language = "kotlin")
                    TopicEmblem(language = "typescript")
                    TopicEmblem(language = "go")
                }
            }
        }
    }
}
