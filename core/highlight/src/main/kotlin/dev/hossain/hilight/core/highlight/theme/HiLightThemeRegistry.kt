package dev.hossain.hilight.core.highlight.theme

import dev.hossain.highlight.engine.HighlightTheme

/**
 * Descriptor for a syntax highlighting theme bundled with HiLight.
 *
 * @property id Stable string identifier persisted in user preferences (e.g. "tomorrow", "atom-one-dark").
 * @property displayName Human-readable name displayed in theme pickers.
 * @property isDark True if the theme is designed for dark mode, false for light mode.
 * @property factory Factory function constructing the [HighlightTheme].
 */
data class HiLightThemeDescriptor(
    val id: String,
    val displayName: String,
    val isDark: Boolean,
    val factory: () -> HighlightTheme,
)

/**
 * Registry of available syntax highlighting themes in HiLight.
 *
 * Persisted theme IDs must be stable strings — never [HighlightTheme.name], and never enum
 * ordinals or list indices, which break if the library renames or reorders themes.
 */
object HiLightThemeRegistry {
    const val DEFAULT_LIGHT_ID = "tomorrow"
    const val DEFAULT_DARK_ID = "tomorrow-night"

    val themes: List<HiLightThemeDescriptor> =
        listOf(
            HiLightThemeDescriptor(
                id = "tomorrow",
                displayName = "Tomorrow Light",
                isDark = false,
                factory = { HighlightTheme.tomorrow() },
            ),
            HiLightThemeDescriptor(
                id = "tomorrow-night",
                displayName = "Tomorrow Night",
                isDark = true,
                factory = { HighlightTheme.tomorrowNight() },
            ),
            HiLightThemeDescriptor(
                id = "atom-one-dark",
                displayName = "Atom One Dark",
                isDark = true,
                factory = { HighlightTheme.atomOneDark() },
            ),
            HiLightThemeDescriptor(
                id = "atom-one-light",
                displayName = "Atom One Light",
                isDark = false,
                factory = { HighlightTheme.atomOneLight() },
            ),
            HiLightThemeDescriptor(
                id = "github-dark",
                displayName = "GitHub Dark",
                isDark = true,
                factory = { HighlightTheme.githubDark() },
            ),
            HiLightThemeDescriptor(
                id = "github-light",
                displayName = "GitHub Light",
                isDark = false,
                factory = { HighlightTheme.githubLight() },
            ),
            HiLightThemeDescriptor(
                id = "dracula-dark",
                displayName = "Dracula",
                isDark = true,
                factory = { HighlightTheme.draculaDark() },
            ),
            HiLightThemeDescriptor(
                id = "alucard-light",
                displayName = "Alucard Light",
                isDark = false,
                factory = { HighlightTheme.alucardLight() },
            ),
        )

    private val themeMap = themes.associateBy { it.id }

    val lightThemes: List<HiLightThemeDescriptor> = themes.filter { !it.isDark }
    val darkThemes: List<HiLightThemeDescriptor> = themes.filter { it.isDark }

    /**
     * Resolves a theme by its stable ID.
     * Returns null if the ID is unknown or unrecognized.
     */
    fun resolve(id: String): HighlightTheme? = themeMap[id]?.factory?.invoke()

    /**
     * Resolves a theme descriptor by its stable ID.
     * Returns null if the ID is unknown.
     */
    fun findDescriptor(id: String): HiLightThemeDescriptor? = themeMap[id]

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
            themeMap.getValue(DEFAULT_DARK_ID).factory()
        } else {
            themeMap.getValue(DEFAULT_LIGHT_ID).factory()
        }
    }
}
