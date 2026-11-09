package dev.hossain.hilight.feature.snippetlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.ui.CodeBlock

/** Describes a single preview tile shown in the [HighlightPreviewStrip]. */
private data class PreviewTile(
    val language: String,
    val label: String,
    val lightTheme: HighlightTheme,
    val darkTheme: HighlightTheme,
    val lightThemeName: String,
    val darkThemeName: String,
    val code: String,
)

/**
 * A horizontally-scrollable row of live [CodeBlock] previews rendered in different theme pairs
 * and languages. Each tile respects the system light/dark theme - no light theme is shown in dark
 * mode and vice versa.
 *
 * Shown on the first-launch empty state to give new users an immediate glimpse of the
 * compose-highlight library before they create their first snippet.
 * Tapping any tile or the attribution label opens the full library Showcase.
 */
@Composable
internal fun HighlightPreviewStrip(
    onOpenShowcase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()

    // Four theme pairs - each pair has a light and dark variant driven by the system theme.
    // Pair 1: Tomorrow (Light / Night)
    // Pair 2: GitHub   (Light / Dark)
    // Pair 3: Atom One (Light / Dark)
    // Pair 4: Alucard  (Light) / Dracula (Dark)
    val tiles =
        remember {
            listOf(
                PreviewTile(
                    language = "kotlin",
                    label = "Kotlin",
                    lightTheme = HighlightTheme.tomorrow(),
                    darkTheme = HighlightTheme.tomorrowNight(),
                    lightThemeName = "Tomorrow",
                    darkThemeName = "Tomorrow Night",
                    code =
                        """
                        fun greet(name: String): String {
                            val msg = "Hello, ${'$'}name!"
                            return msg
                        }
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "python",
                    label = "Python",
                    lightTheme = HighlightTheme.githubLight(),
                    darkTheme = HighlightTheme.githubDark(),
                    lightThemeName = "GitHub Light",
                    darkThemeName = "GitHub Dark",
                    code =
                        """
                        def fibonacci(n: int) -> int:
                            if n <= 1:
                                return n
                            return fibonacci(n - 1) + fibonacci(n - 2)
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "typescript",
                    label = "TypeScript",
                    lightTheme = HighlightTheme.atomOneLight(),
                    darkTheme = HighlightTheme.atomOneDark(),
                    lightThemeName = "Atom One Light",
                    darkThemeName = "Atom One Dark",
                    code =
                        """
                        type Result<T> =
                          | { ok: true; value: T }
                          | { ok: false; error: string }
                          | { ok: "pending"; progress: number };
                        """.trimIndent(),
                ),
                PreviewTile(
                    language = "rust",
                    label = "Rust",
                    lightTheme = HighlightTheme.alucardLight(),
                    darkTheme = HighlightTheme.draculaDark(),
                    lightThemeName = "Alucard Light",
                    darkThemeName = "Dracula",
                    code =
                        """
                        fn main() {
                            let msg = String::from("Hello");
                            println!("{}", msg);
                        }
                        """.trimIndent(),
                ),
            )
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Responsive card width: show 1 card + ~30% peek on phones, ~2 on landscape/medium,
            // ~3 on tablets - so the strip always hints at more content to scroll.
            val cardWidth =
                when {
                    maxWidth < 600.dp -> maxWidth * 0.72f

                    // phone portrait & landscape
                    maxWidth < 840.dp -> maxWidth * 0.45f

                    // small tablet
                    else -> maxWidth * 0.30f // large tablet
                }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(tiles, key = { it.language }) { tile ->
                    val activeTheme = if (isDark) tile.darkTheme else tile.lightTheme

                    // CodeBlock already renders the language chip in its header -
                    // no separate label row needed. Line numbers are explicitly disabled
                    // regardless of user settings to keep the compact preview tiles clean.
                    CodeBlock(
                        code = tile.code,
                        language = tile.language,
                        appearanceSettings = LocalAppearanceSettings.current.copy(showLineNumbers = false),
                        highlightTheme = activeTheme,
                        showCopyButton = false,
                        onLanguageClick = onOpenShowcase,
                        modifier =
                            Modifier
                                .width(cardWidth)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClick = onOpenShowcase),
                    )
                }
            }
        }

        // Attribution
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenShowcase)
                    .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Powered by ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "compose-highlight",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "➡ Explore",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
