package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceSettingsRepositoryTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var repository: AppearanceSettingsRepository
    private lateinit var dataStore: DataStore<Preferences>

    @Before
    fun setup() {
        dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("test.preferences_pb") },
            )
        repository = AppearanceSettingsRepositoryImpl(dataStore)
    }

    @Test
    fun defaultSettings_emittedWhenEmpty() =
        testScope.runTest {
            repository.settings.test {
                val initial = awaitItem()
                assertThat(initial).isEqualTo(AppearanceSettings.Default)
            }
        }

    @Test
    fun malformedThemeMode_fallsBackToDefault() =
        testScope.runTest {
            // Manually write an invalid ThemeMode string into preferences
            dataStore.edit { prefs ->
                prefs[stringPreferencesKey("theme_mode")] = "INVALID_NONEXISTENT_THEME_MODE"
            }

            repository.settings.test {
                val settings = awaitItem()
                // Must fall back to Default.themeMode without throwing exception
                assertThat(settings.themeMode).isEqualTo(AppearanceSettings.Default.themeMode)
            }
        }

    @Test
    fun updateIndividualFields_persistsCorrectly() =
        testScope.runTest {
            repository.settings.test {
                assertThat(awaitItem()).isEqualTo(AppearanceSettings.Default)

                repository.setThemeMode(ThemeMode.DARK)
                assertThat(awaitItem().themeMode).isEqualTo(ThemeMode.DARK)

                repository.setLightThemeId("solarized")
                assertThat(awaitItem().lightThemeId).isEqualTo("solarized")

                repository.setDarkThemeId("dracula")
                assertThat(awaitItem().darkThemeId).isEqualTo("dracula")

                repository.setFontSize(20)
                assertThat(awaitItem().fontSize).isEqualTo(20)

                repository.setMonospaceFamily("jetbrains-mono")
                assertThat(awaitItem().monospaceFamily).isEqualTo("jetbrains-mono")

                repository.setShowLineNumbers(false)
                assertThat(awaitItem().showLineNumbers).isFalse()

                repository.setSoftWrap(false)
                assertThat(awaitItem().softWrap).isFalse()

                repository.setSnippetListViewMode(SnippetListViewMode.COMPACT)
                assertThat(awaitItem().snippetListViewMode).isEqualTo(SnippetListViewMode.COMPACT)
            }
        }

    @Test
    fun updateSettings_persistsAllFields() =
        testScope.runTest {
            val custom =
                AppearanceSettings(
                    themeMode = ThemeMode.LIGHT,
                    lightThemeId = "nord-light",
                    darkThemeId = "nord-dark",
                    fontSize = 16,
                    monospaceFamily = "fira-code",
                    showLineNumbers = false,
                    softWrap = false,
                    snippetListViewMode = SnippetListViewMode.COMPACT,
                )

            repository.updateSettings(custom)

            repository.settings.test {
                val settings = awaitItem()
                assertThat(settings).isEqualTo(custom)
            }
        }
}
