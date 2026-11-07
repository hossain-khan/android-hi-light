package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.hossain.hilight.core.model.PlaygroundSettings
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
class PlaygroundSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : PlaygroundSettingsRepository {
    private object Keys {
        val PLAYGROUND_ENABLED = booleanPreferencesKey("playground_enabled")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("playground_disclaimer_accepted")
        val CACHED_ATTRIBUTIONS_JSON = stringPreferencesKey("playground_cached_attributions_json")
    }

    override val settings: Flow<PlaygroundSettings> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                PlaygroundSettings(
                    isEnabled = prefs[Keys.PLAYGROUND_ENABLED] ?: false,
                    hasAcceptedDisclaimer = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false,
                )
            }

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.PLAYGROUND_ENABLED] = enabled
        }
    }

    override suspend fun setDisclaimerAccepted(accepted: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.DISCLAIMER_ACCEPTED] = accepted
        }
    }

    override val cachedAttributionsJson: Flow<String?> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                prefs[Keys.CACHED_ATTRIBUTIONS_JSON]
            }

    override suspend fun setCachedAttributionsJson(json: String) {
        dataStore.edit { prefs ->
            prefs[Keys.CACHED_ATTRIBUTIONS_JSON] = json
        }
    }
}
