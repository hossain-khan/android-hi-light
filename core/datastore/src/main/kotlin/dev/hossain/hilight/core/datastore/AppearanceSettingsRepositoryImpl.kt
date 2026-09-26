package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.ThemeMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class AppearanceSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : AppearanceSettingsRepository {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LIGHT_THEME_ID = stringPreferencesKey("light_theme_id")
        val DARK_THEME_ID = stringPreferencesKey("dark_theme_id")
        val FONT_SIZE = intPreferencesKey("font_size")
        val MONOSPACE_FAMILY = stringPreferencesKey("monospace_family")
        val SHOW_LINE_NUMBERS = booleanPreferencesKey("show_line_numbers")
        val SOFT_WRAP = booleanPreferencesKey("soft_wrap")
        val SNIPPET_LIST_VIEW_MODE = stringPreferencesKey("snippet_list_view_mode")
    }

    override val settings: Flow<AppearanceSettings> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                val themeMode =
                    runCatching {
                        prefs[Keys.THEME_MODE]?.let { ThemeMode.valueOf(it) }
                    }.getOrNull() ?: AppearanceSettings.Default.themeMode

                val lightThemeId =
                    prefs[Keys.LIGHT_THEME_ID]
                        ?: AppearanceSettings.Default.lightThemeId

                val darkThemeId =
                    prefs[Keys.DARK_THEME_ID]
                        ?: AppearanceSettings.Default.darkThemeId

                val fontSize =
                    prefs[Keys.FONT_SIZE]
                        ?: AppearanceSettings.Default.fontSize

                val monospaceFamily =
                    prefs[Keys.MONOSPACE_FAMILY]
                        ?: AppearanceSettings.Default.monospaceFamily

                val showLineNumbers =
                    prefs[Keys.SHOW_LINE_NUMBERS]
                        ?: AppearanceSettings.Default.showLineNumbers

                val softWrap =
                    prefs[Keys.SOFT_WRAP]
                        ?: AppearanceSettings.Default.softWrap

                val snippetListViewMode =
                    runCatching {
                        prefs[Keys.SNIPPET_LIST_VIEW_MODE]?.let { SnippetListViewMode.valueOf(it) }
                    }.getOrNull() ?: AppearanceSettings.Default.snippetListViewMode

                AppearanceSettings(
                    themeMode = themeMode,
                    lightThemeId = lightThemeId,
                    darkThemeId = darkThemeId,
                    fontSize = fontSize,
                    monospaceFamily = monospaceFamily,
                    showLineNumbers = showLineNumbers,
                    softWrap = softWrap,
                    snippetListViewMode = snippetListViewMode,
                )
            }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setLightThemeId(id: String) {
        dataStore.edit { it[Keys.LIGHT_THEME_ID] = id }
    }

    override suspend fun setDarkThemeId(id: String) {
        dataStore.edit { it[Keys.DARK_THEME_ID] = id }
    }

    override suspend fun setFontSize(size: Int) {
        dataStore.edit { it[Keys.FONT_SIZE] = size }
    }

    override suspend fun setMonospaceFamily(family: String) {
        dataStore.edit { it[Keys.MONOSPACE_FAMILY] = family }
    }

    override suspend fun setShowLineNumbers(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_LINE_NUMBERS] = show }
    }

    override suspend fun setSoftWrap(softWrap: Boolean) {
        dataStore.edit { it[Keys.SOFT_WRAP] = softWrap }
    }

    override suspend fun setSnippetListViewMode(mode: SnippetListViewMode) {
        dataStore.edit { it[Keys.SNIPPET_LIST_VIEW_MODE] = mode.name }
    }

    override suspend fun updateSettings(settings: AppearanceSettings) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.LIGHT_THEME_ID] = settings.lightThemeId
            prefs[Keys.DARK_THEME_ID] = settings.darkThemeId
            prefs[Keys.FONT_SIZE] = settings.fontSize
            prefs[Keys.MONOSPACE_FAMILY] = settings.monospaceFamily
            prefs[Keys.SHOW_LINE_NUMBERS] = settings.showLineNumbers
            prefs[Keys.SOFT_WRAP] = settings.softWrap
            prefs[Keys.SNIPPET_LIST_VIEW_MODE] = settings.snippetListViewMode.name
        }
    }
}
