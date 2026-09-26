package dev.hossain.hilight.core.datastore

import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface AppearanceSettingsRepository {
    val settings: Flow<AppearanceSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setLightThemeId(id: String)

    suspend fun setDarkThemeId(id: String)

    suspend fun setFontSize(size: Int)

    suspend fun setMonospaceFamily(family: String)

    suspend fun setShowLineNumbers(show: Boolean)

    suspend fun setSoftWrap(softWrap: Boolean)

    suspend fun setSnippetListViewMode(mode: SnippetListViewMode)

    suspend fun updateSettings(settings: AppearanceSettings)
}
