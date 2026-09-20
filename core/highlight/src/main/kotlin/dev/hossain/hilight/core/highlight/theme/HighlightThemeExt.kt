package dev.hossain.hilight.core.highlight.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.hossain.highlight.engine.HighlightTheme

/**
 * Determines whether this [HighlightTheme] is designed for a dark background.
 *
 * Checks the registered [HiLightThemeDescriptor] first. If unrecognized or custom,
 * calculates relative luminance on [HighlightTheme.backgroundColor] (luminance < 0.5f).
 * Falls back to checking [HighlightTheme.defaultTextColor] or defaulting to true.
 */
fun HighlightTheme.isDarkTheme(): Boolean {
    val descriptor = HiLightThemeRegistry.findDescriptor(name)
    if (descriptor != null) {
        return descriptor.isDark
    }
    if (backgroundColor != Color.Unspecified && backgroundColor != Color.Transparent) {
        return backgroundColor.luminance() < 0.5f
    }
    if (defaultTextColor != Color.Unspecified && defaultTextColor != Color.Transparent) {
        return defaultTextColor.luminance() > 0.5f
    }
    return true
}
