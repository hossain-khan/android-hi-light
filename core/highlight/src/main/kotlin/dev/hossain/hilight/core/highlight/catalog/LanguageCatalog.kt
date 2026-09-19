package dev.hossain.hilight.core.highlight.catalog

import dev.hossain.highlight.engine.HighlightEngine
import dev.hossain.highlight.engine.HighlightLanguage

/**
 * Catalog of syntax highlighting languages supported by Snippet and compose-highlight.
 * Exposes language listings and extension mapping backed by the official [HighlightLanguage] catalog.
 */
object LanguageCatalog {
    @Volatile
    private var cachedSupportedLanguages: List<String>? = null

    /**
     * Primary supported languages, curated for high visibility and quick access in pickers.
     * Backed by [HighlightLanguage.primary].
     */
    val primaryLanguages: List<String> = HighlightLanguage.primary

    /**
     * Full list of recognized languages in sorted order (194 languages supported by compose-highlight).
     * Backed by [HighlightLanguage.all].
     */
    val allLanguages: List<String> = HighlightLanguage.all

    /**
     * Retrieves the complete list of supported languages using compose-highlight's
     * [HighlightEngine.supportedLanguages] API.
     *
     * Caches the result in memory so subsequent calls return immediately without a JS bridge round-trip.
     * Falls back to [allLanguages] on failure.
     */
    suspend fun supportedLanguages(engine: HighlightEngine): List<String> {
        cachedSupportedLanguages?.let { return it }
        val languages =
            engine
                .supportedLanguages()
                .getOrElse { HighlightLanguage.all }
        if (languages.isNotEmpty()) {
            cachedSupportedLanguages = languages
        }
        return languages
    }

    /**
     * Checks if the given language identifier is supported.
     */
    fun isSupported(language: String): Boolean = HighlightLanguage.isSupported(language)

    /**
     * Resolves a language identifier, alias, or file extension to its canonical
     * Highlight.js grammar name.
     */
    fun canonicalName(alias: String): String? = HighlightLanguage.canonicalName(alias)

    /**
     * Resolves a file extension (without leading dot) to a supported language identifier.
     */
    fun fromExtension(extension: String): String? = HighlightLanguage.fromExtension(extension)
}
