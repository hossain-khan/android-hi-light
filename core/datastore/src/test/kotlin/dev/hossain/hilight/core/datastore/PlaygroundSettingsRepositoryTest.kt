package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.PlaygroundSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class PlaygroundSettingsRepositoryTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var repository: PlaygroundSettingsRepository
    private lateinit var dataStore: DataStore<Preferences>

    @Before
    fun setup() {
        dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("test_playground.preferences_pb") },
            )
        repository = PlaygroundSettingsRepositoryImpl(dataStore)
    }

    @Test
    fun defaultSettings_emittedWhenEmpty() =
        testScope.runTest {
            repository.settings.test {
                val initial = awaitItem()
                assertThat(initial).isEqualTo(PlaygroundSettings.Default)
                assertThat(initial.isEnabled).isFalse()
                assertThat(initial.hasAcceptedDisclaimer).isFalse()
            }
        }

    @Test
    fun setEnabled_persistsAndEmitsUpdatedValue() =
        testScope.runTest {
            repository.settings.test {
                assertThat(awaitItem().isEnabled).isFalse()

                repository.setEnabled(true)
                assertThat(awaitItem().isEnabled).isTrue()

                repository.setEnabled(false)
                assertThat(awaitItem().isEnabled).isFalse()
            }
        }

    @Test
    fun setDisclaimerAccepted_persistsAndEmitsUpdatedValue() =
        testScope.runTest {
            repository.settings.test {
                assertThat(awaitItem().hasAcceptedDisclaimer).isFalse()

                repository.setDisclaimerAccepted(true)
                assertThat(awaitItem().hasAcceptedDisclaimer).isTrue()
            }
        }

    @Test
    fun cachedAttributionsJson_defaultsToNullAndPersistsValue() =
        testScope.runTest {
            repository.cachedAttributionsJson.test {
                assertThat(awaitItem()).isNull()

                val testJson = "{\"status\":\"ok\"}"
                repository.setCachedAttributionsJson(testJson)
                assertThat(awaitItem()).isEqualTo(testJson)
            }
        }
}
