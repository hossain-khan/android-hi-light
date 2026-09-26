package dev.hossain.hilight.core.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lightThemeId: String = "tomorrow",
    val darkThemeId: String = "tomorrow-night",
    val fontSize: Int = 14,
    val monospaceFamily: String = "default",
    val showLineNumbers: Boolean = true,
    val softWrap: Boolean = true,
    val snippetListViewMode: SnippetListViewMode = SnippetListViewMode.CARDS,
) {
    companion object {
        val Default = AppearanceSettings()
    }
}
