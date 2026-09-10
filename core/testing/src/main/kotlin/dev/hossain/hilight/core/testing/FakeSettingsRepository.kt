package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository(
    initialSettings: AppearanceSettings = AppearanceSettings.Default,
) : SettingsRepository {
    private val _settings = MutableStateFlow(initialSettings)
    override val settings: Flow<AppearanceSettings> = _settings.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    override suspend fun setLightThemeId(id: String) {
        _settings.value = _settings.value.copy(lightThemeId = id)
    }

    override suspend fun setDarkThemeId(id: String) {
        _settings.value = _settings.value.copy(darkThemeId = id)
    }

    override suspend fun setFontSize(size: Int) {
        _settings.value = _settings.value.copy(fontSize = size)
    }

    override suspend fun setMonospaceFamily(family: String) {
        _settings.value = _settings.value.copy(monospaceFamily = family)
    }

    override suspend fun setShowLineNumbers(show: Boolean) {
        _settings.value = _settings.value.copy(showLineNumbers = show)
    }

    override suspend fun setSoftWrap(softWrap: Boolean) {
        _settings.value = _settings.value.copy(softWrap = softWrap)
    }

    override suspend fun updateSettings(settings: AppearanceSettings) {
        _settings.value = settings
    }
}
