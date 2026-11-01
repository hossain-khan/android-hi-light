package dev.hossain.hilight.core.highlight.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.engine.HljsSelectors
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews

/**
 * Compact pill displaying circular syntax highlight color indicators for a given [HighlightTheme].
 *
 * Displays up to 4 primary syntax token colors:
 * 1. Default text color ([HighlightTheme.defaultTextColor])
 * 2. Keyword color ([HljsSelectors.KEYWORD])
 * 3. String color ([HljsSelectors.STRING])
 * 4. Comment color ([HljsSelectors.COMMENT])
 */
@Composable
fun ThemePalettePreview(
    theme: HighlightTheme,
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    containerColor: Color? = null,
) {
    val keywordColor = theme.colorMap[HljsSelectors.KEYWORD]?.color?.takeIf { it != Color.Unspecified }
    val stringColor = theme.colorMap[HljsSelectors.STRING]?.color?.takeIf { it != Color.Unspecified }
    val commentColor = theme.colorMap[HljsSelectors.COMMENT]?.color?.takeIf { it != Color.Unspecified }

    val resolvedBg =
        containerColor
            ?: theme.backgroundColor.takeIf { it != Color.Unspecified }
            ?: MaterialTheme.colorScheme.surfaceContainerHighest

    val isDarkBg = resolvedBg.luminance() < 0.5f

    // Pill background and border provide subtle contrast against the parent container
    val pillBg =
        if (isDarkBg) {
            Color.Black.copy(alpha = 0.35f)
        } else {
            Color.Black.copy(alpha = 0.06f)
        }
    val pillBorder =
        if (isDarkBg) {
            Color.White.copy(alpha = 0.15f)
        } else {
            Color.Black.copy(alpha = 0.12f)
        }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = pillBg,
        border = BorderStroke(1.dp, pillBorder),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThemeColorDot(
                color =
                    theme.defaultTextColor.takeIf { it != Color.Unspecified }
                        ?: (if (isDarkBg) Color.White else Color.Black),
                size = dotSize,
            )
            keywordColor?.let { ThemeColorDot(color = it, size = dotSize) }
            stringColor?.let { ThemeColorDot(color = it, size = dotSize) }
            commentColor?.let { ThemeColorDot(color = it, size = dotSize) }
        }
    }
}

/**
 * A single circular color indicator dot.
 */
@Composable
fun ThemeColorDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier =
            modifier
                .size(size)
                .clip(CircleShape)
                .background(color),
    )
}

@ThemePreviews
@Composable
private fun ThemePalettePreviewDarkPreview() {
    HiLightTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ThemePalettePreview(theme = HighlightTheme.tomorrowNight())
            ThemePalettePreview(theme = HighlightTheme.draculaDark())
            ThemePalettePreview(theme = HighlightTheme.atomOneDark())
        }
    }
}

@ThemePreviews
@Composable
private fun ThemePalettePreviewLightPreview() {
    HiLightTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ThemePalettePreview(theme = HighlightTheme.tomorrow())
            ThemePalettePreview(theme = HighlightTheme.githubLight())
            ThemePalettePreview(theme = HighlightTheme.atomOneLight())
        }
    }
}
