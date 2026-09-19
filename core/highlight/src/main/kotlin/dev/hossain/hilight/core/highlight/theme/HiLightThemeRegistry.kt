package dev.hossain.hilight.core.highlight.theme

import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.highlight.engine.HighlightThemeDescriptor

/**
 * Typealias for [HighlightThemeDescriptor] from `compose-highlight`.
 * Retained for backward source compatibility across feature modules.
 */
typealias HiLightThemeDescriptor = HighlightThemeDescriptor

/**
 * Registry of available syntax highlighting themes in Snippet.
 *
 * Backed directly by compose-highlight's first-party [HighlightTheme.bundled],
 * [HighlightTheme.bundledLight], and [HighlightTheme.bundledDark] APIs.
 *
 * Provides backward-compatible alias mapping for legacy persisted theme IDs
 * ("github-light", "dracula-dark", "alucard-light").
 */
object HiLightThemeRegistry {
    const val DEFAULT_LIGHT_ID = "tomorrow"
    const val DEFAULT_DARK_ID = "tomorrow-night"

    /**
     * Map of legacy or alternate theme IDs previously used in Snippet to their canonical
     * upstream IDs in [HighlightTheme.bundled].
     */
    private val legacyIdAliases: Map<String, String> =
        mapOf(
            "github-light" to "github",
            "dracula-dark" to "dracula",
            "alucard-light" to "alucard",
        )

    /**
     * Resolves a theme ID to its canonical upstream identifier.
     */
    fun canonicalId(id: String): String = legacyIdAliases[id] ?: id

    /**
     * All bundled themes in canonical order. Backed by [HighlightTheme.bundled].
     */
    val themes: List<HighlightThemeDescriptor>
        get() = HighlightTheme.bundled

    /**
     * Bundled themes designed for light backgrounds. Backed by [HighlightTheme.bundledLight].
     */
    val lightThemes: List<HighlightThemeDescriptor>
        get() = HighlightTheme.bundledLight

    /**
     * Bundled themes designed for dark backgrounds. Backed by [HighlightTheme.bundledDark].
     */
    val darkThemes: List<HighlightThemeDescriptor>
        get() = HighlightTheme.bundledDark

    /**
     * Resolves a theme by its stable ID (supporting legacy aliases).
     * Returns null if the ID is unknown or unrecognized.
     */
    fun resolve(id: String): HighlightTheme? = HighlightTheme.findBundledById(canonicalId(id))?.theme

    /**
     * Resolves a theme descriptor by its stable ID (supporting legacy aliases).
     * Returns null if the ID is unknown.
     */
    fun findDescriptor(id: String): HighlightThemeDescriptor? = HighlightTheme.findBundledById(canonicalId(id))

    /**
     * Resolves a theme by its stable ID, or falls back to the default theme for the current mode.
     * If an unknown ID is encountered, [onUnknownId] is invoked so the caller can reset the
     * stored preference to avoid silently re-failing on subsequent app launches.
     */
    fun resolveOrDefault(
        id: String,
        isDark: Boolean,
        onUnknownId: (() -> Unit)? = null,
    ): HighlightTheme {
        val resolved = resolve(id)
        if (resolved != null) return resolved

        // Unknown theme ID encountered
        onUnknownId?.invoke()
        return if (isDark) {
            HighlightTheme.findBundledById(DEFAULT_DARK_ID)?.theme ?: HighlightTheme.tomorrowNight()
        } else {
            HighlightTheme.findBundledById(DEFAULT_LIGHT_ID)?.theme ?: HighlightTheme.tomorrow()
        }
    }
}
