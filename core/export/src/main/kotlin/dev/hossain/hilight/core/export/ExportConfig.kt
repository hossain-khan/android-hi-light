package dev.hossain.hilight.core.export

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Gradient background styles for exported snippet images (Carbon/Ray.so style).
 */
enum class ExportBackground(
    val displayName: String,
    val brush: Brush,
    val isTransparent: Boolean = false,
) {
    TRANSPARENT(
        displayName = "Transparent",
        brush = Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
        isTransparent = true,
    ),
    BREEZE(
        displayName = "Breeze",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFF0D9488), Color(0xFF2563EB), Color(0xFF7C3AED)),
            ),
    ),
    MIDNIGHT(
        displayName = "Midnight",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF312E81)),
            ),
    ),
    SUNSET(
        displayName = "Sunset",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFD97706)),
            ),
    ),
    EMERALD(
        displayName = "Emerald",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF10B981)),
            ),
    ),
    OBSIDIAN(
        displayName = "Obsidian",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFF18181B), Color(0xFF27272A), Color(0xFF18181B)),
            ),
    ),
    AMETHYST(
        displayName = "Amethyst",
        brush =
            Brush.linearGradient(
                listOf(Color(0xFF581C87), Color(0xFF701A75), Color(0xFF831843)),
            ),
    ),
}

/**
 * Configuration options for rendering a snippet as an exportable image.
 */
data class ExportConfig(
    val background: ExportBackground = ExportBackground.BREEZE,
    val themeId: String = "atom-one-dark",
    val paddingDp: Int = 24,
    val showLineNumbers: Boolean = true,
    val showTitleBar: Boolean = false,
    val showWindowControls: Boolean = true,
    val showTitle: Boolean = true,
    val showLanguage: Boolean = true,
    val lineRange: IntRange? = null,
    val highlightedLines: Set<Int> = emptySet(),
)
