package dev.hossain.hilight.core.designsystem.theme

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Multi-preview annotation providing both Light and Dark mode previews.
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Light Mode",
    group = "Theme",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
)
@Preview(
    name = "Dark Mode",
    group = "Theme",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
annotation class ThemePreviews

/**
 * Multi-preview annotation covering the three adaptive window sizes:
 * 1. Compact phone (< 600dp)
 * 2. Unfolded foldable (600dp - 839dp)
 * 3. 10-inch tablet (>= 840dp)
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(
    name = "Compact Phone",
    group = "Devices",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
)
@Preview(
    name = "Unfolded Foldable",
    group = "Devices",
    device = "spec:width=673dp,height=841dp,dpi=420",
    showBackground = true,
)
@Preview(
    name = "10-inch Tablet",
    group = "Devices",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    showBackground = true,
)
annotation class DevicePreviews
