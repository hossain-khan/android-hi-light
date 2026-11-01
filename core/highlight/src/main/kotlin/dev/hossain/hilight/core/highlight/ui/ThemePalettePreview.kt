package dev.hossain.hilight.core.highlight.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.engine.HljsSelectors
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews

const val THEME_COLOR_DOT_TEST_TAG = "theme_color_dot"

/**
 * Returns true if this color represents a dark surface (luminance below 0.5).
 */
fun Color.isDarkSurface(): Boolean = luminance() < 0.5f

/**
 * Resolves a light color token from [ColorScheme] guaranteed to contrast against dark backgrounds
 * regardless of whether the active app theme is light or dark.
 */
fun ColorScheme.contrastLightColor(): Color = if (surface.isDarkSurface()) onSurface else inverseOnSurface

/**
 * Resolves a dark color token from [ColorScheme] guaranteed to contrast against light backgrounds
 * regardless of whether the active app theme is light or dark.
 */
fun ColorScheme.contrastDarkColor(): Color = if (surface.isDarkSurface()) inverseOnSurface else onSurface

/**
 * Resolves a high-contrast pill container background and border for arbitrary syntax theme backgrounds.
 *
 * Syntax themes define arbitrary author-selected background colors (e.g. `#1d1f21` for Tomorrow Night,
 * `#ffffff` for GitHub Light, `#282a36` for Dracula) rather than MaterialTheme tokens. To guarantee
 * legible contrast on any arbitrary background, a calibrated translucent scrim is applied.
 */
fun resolveThemePillContrast(
    containerBg: Color,
    scrimColor: Color = Color.Black,
    lightBorderColor: Color = Color.White,
): Pair<Color, Color> {
    val isDark = containerBg.isDarkSurface()
    val bg = if (isDark) scrimColor.copy(alpha = 0.35f) else scrimColor.copy(alpha = 0.06f)
    val border = if (isDark) lightBorderColor.copy(alpha = 0.15f) else scrimColor.copy(alpha = 0.12f)
    return bg to border
}

/**
 * Resolves an unselected label text color that is legible against arbitrary syntax theme backgrounds.
 */
fun resolveThemeTextColor(
    theme: HighlightTheme,
    containerBg: Color,
    fallbackDark: Color = Color.White,
    fallbackLight: Color = Color.Black,
): Color {
    val isDark = containerBg.isDarkSurface()
    return theme.defaultTextColor.takeIf { it != Color.Unspecified }
        ?: if (isDark) fallbackDark.copy(alpha = 0.9f) else fallbackLight.copy(alpha = 0.85f)
}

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

    val lightColor = MaterialTheme.colorScheme.contrastLightColor()
    val darkColor = MaterialTheme.colorScheme.contrastDarkColor()

    val (pillBg, pillBorder) =
        resolveThemePillContrast(
            containerBg = resolvedBg,
            scrimColor = MaterialTheme.colorScheme.scrim,
            lightBorderColor = lightColor,
        )
    val textColor =
        resolveThemeTextColor(
            theme = theme,
            containerBg = resolvedBg,
            fallbackDark = lightColor,
            fallbackLight = darkColor,
        )

    Surface(
        shape = MaterialTheme.shapes.medium,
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
                color = textColor,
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
                .testTag(THEME_COLOR_DOT_TEST_TAG)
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
