package dev.hossain.hilight.core.highlight.provider

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import dev.hossain.highlight.ui.HighlightThemeProvider
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings

/**
 * Composition local providing the active [AppearanceSettings] across the UI hierarchy.
 */
val LocalAppearanceSettings = compositionLocalOf { AppearanceSettings.Default }

/**
 * Root-level highlight provider for HiLight.
 *
 * Wraps [HighlightThemeProvider] to mount a single shared WebView highlighting engine
 * for the entire application lifetime (Decision D11) and provides [LocalAppearanceSettings]
 * to all compose highlight components in the hierarchy.
 *
 * ## Lifecycle & Architecture (Decision D11)
 * Mounting at the application root guarantees:
 * 1. **Zero navigation latency**: Screens navigating between list, detail, and editor never pay
 *    the ~120–180ms WebView cold-start cost.
 * 2. **Instant theme switching**: Changing user theme preferences triggers Compose recomposition,
 *    updating styles without destroying or re-instantiating the background WebView.
 *
 * ## Documented Trade-offs (per design spec §5 & M2 plan)
 * 1. **Heap Retention**: The underlying [dev.hossain.highlight.engine.HighlightEngine] retains approximately
 *    1–2MB of heap while the application is backgrounded. This is an explicit, intentional architectural
 *    trade-off for instantaneous snippet rendering across the app.
 * 2. **IDE Inspection / Preview Mode**: Under [androidx.compose.ui.platform.LocalInspectionMode], the provider
 *    short-circuits and provides theme color mappings without instantiating a WebView engine.
 *    Consequently, Compose `@Preview` composables render code as unhighlighted plain text. This is expected
 *    behavior, not a bug.
 *
 * @param appearanceSettings Current user appearance configuration, providing theme IDs.
 * @param darkTheme Whether dark mode is currently active (defaults to system dark theme).
 * @param onResetStoredThemeId Callback triggered when a persisted theme ID cannot be resolved
 *   and needs to be reset in DataStore.
 * @param content The composable tree consuming the highlight engine and themes.
 */
@Composable
fun HiLightHighlightProvider(
    appearanceSettings: AppearanceSettings,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onResetStoredThemeId: ((isDark: Boolean, fallbackId: String) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val lightTheme =
        remember(appearanceSettings.lightThemeId) {
            HiLightThemeRegistry.resolveOrDefault(
                id = appearanceSettings.lightThemeId,
                isDark = false,
                onUnknownId = {
                    onResetStoredThemeId?.invoke(false, HiLightThemeRegistry.DEFAULT_LIGHT_ID)
                },
            )
        }

    val darkHighlightTheme =
        remember(appearanceSettings.darkThemeId) {
            HiLightThemeRegistry.resolveOrDefault(
                id = appearanceSettings.darkThemeId,
                isDark = true,
                onUnknownId = {
                    onResetStoredThemeId?.invoke(true, HiLightThemeRegistry.DEFAULT_DARK_ID)
                },
            )
        }

    CompositionLocalProvider(
        LocalAppearanceSettings provides appearanceSettings,
    ) {
        HighlightThemeProvider(
            darkTheme = darkTheme,
            lightHighlightTheme = lightTheme,
            darkHighlightTheme = darkHighlightTheme,
            content = content,
        )
    }
}
