package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.AppearanceSettingsRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {
    private lateinit var fakeDatastoreRepo: FakeAppearanceSettingsRepo
    private lateinit var settingsRepository: SettingsRepository

    @Before
    fun setup() {
        fakeDatastoreRepo = FakeAppearanceSettingsRepo()
        settingsRepository = SettingsRepositoryImpl(fakeDatastoreRepo)
    }

    @Test
    fun delegatesToAppearanceSettingsRepository() =
        runTest {
            settingsRepository.settings.test {
                assertThat(awaitItem()).isEqualTo(AppearanceSettings.Default)

                settingsRepository.setThemeMode(ThemeMode.DARK)
                val updated = awaitItem()
                assertThat(updated.themeMode).isEqualTo(ThemeMode.DARK)

                settingsRepository.setLightThemeId("solarized-light")
                val withTheme = awaitItem()
                assertThat(withTheme.lightThemeId).isEqualTo("solarized-light")

                settingsRepository.setFontSize(18)
                val withFont = awaitItem()
                assertThat(withFont.fontSize).isEqualTo(18)
            }
        }

    private class FakeAppearanceSettingsRepo : AppearanceSettingsRepository {
        private val state = MutableStateFlow(AppearanceSettings.Default)
        override val settings: Flow<AppearanceSettings> = state

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setLightThemeId(id: String) {
            state.value = state.value.copy(lightThemeId = id)
        }

        override suspend fun setDarkThemeId(id: String) {
            state.value = state.value.copy(darkThemeId = id)
        }

        override suspend fun setFontSize(size: Int) {
            state.value = state.value.copy(fontSize = size)
        }

        override suspend fun setMonospaceFamily(family: String) {
            state.value = state.value.copy(monospaceFamily = family)
        }

        override suspend fun setShowLineNumbers(show: Boolean) {
            state.value = state.value.copy(showLineNumbers = show)
        }

        override suspend fun setSoftWrap(softWrap: Boolean) {
            state.value = state.value.copy(softWrap = softWrap)
        }

        override suspend fun updateSettings(settings: AppearanceSettings) {
            state.value = settings
        }
    }
}
