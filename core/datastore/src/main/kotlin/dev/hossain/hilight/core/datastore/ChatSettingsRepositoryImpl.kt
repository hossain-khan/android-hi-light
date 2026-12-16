package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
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
class ChatSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val secureCredentialStore: SecureCredentialStore,
) : ChatSettingsRepository {
    private object Keys {
        val CHAT_PROVIDER = stringPreferencesKey("chat_provider")
        val CHAT_API_KEY = stringPreferencesKey("chat_api_key")
        val CHAT_CUSTOM_MODEL = stringPreferencesKey("chat_custom_model")
        val CHAT_CUSTOM_ENDPOINT = stringPreferencesKey("chat_custom_endpoint")
        val CHAT_AUTO_TITLE_AND_TAGGING = booleanPreferencesKey("chat_auto_title_and_tagging")
        val CHAT_CREDENTIALS_REVISION = intPreferencesKey("chat_credentials_revision")
    }

    override val settings: Flow<ChatSettings> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                val provider =
                    runCatching {
                        prefs[Keys.CHAT_PROVIDER]?.let { ChatProvider.valueOf(it) }
                    }.getOrNull() ?: ChatSettings.Default.provider

                val legacyApiKey = prefs[Keys.CHAT_API_KEY]
                val apiKey: String =
                    if (!legacyApiKey.isNullOrBlank()) {
                        runCatching {
                            secureCredentialStore.write(CredentialKey.CHAT_API_KEY, legacyApiKey)
                            dataStore.edit { it.remove(Keys.CHAT_API_KEY) }
                            legacyApiKey
                        }.getOrElse {
                            // Migration failure leaves the old value intact
                            legacyApiKey
                        }
                    } else {
                        secureCredentialStore.read(CredentialKey.CHAT_API_KEY) ?: ChatSettings.Default.apiKey
                    }

                val customModel = prefs[Keys.CHAT_CUSTOM_MODEL] ?: ChatSettings.Default.customModel
                val customEndpoint = prefs[Keys.CHAT_CUSTOM_ENDPOINT] ?: ChatSettings.Default.customEndpointUrl
                val autoTitleAndTagging =
                    prefs[Keys.CHAT_AUTO_TITLE_AND_TAGGING] ?: ChatSettings.Default.autoTitleAndTagging

                ChatSettings(
                    provider = provider,
                    apiKey = apiKey,
                    customModel = customModel,
                    customEndpointUrl = customEndpoint,
                    autoTitleAndTagging = autoTitleAndTagging,
                )
            }

    override suspend fun setProvider(provider: ChatProvider) {
        dataStore.edit { prefs ->
            prefs[Keys.CHAT_PROVIDER] = provider.name
        }
    }

    override suspend fun setApiKey(apiKey: String) {
        if (apiKey.isBlank()) {
            secureCredentialStore.remove(CredentialKey.CHAT_API_KEY)
        } else {
            secureCredentialStore.write(CredentialKey.CHAT_API_KEY, apiKey)
        }
        dataStore.edit { prefs ->
            prefs.remove(Keys.CHAT_API_KEY)
            val currentRev = prefs[Keys.CHAT_CREDENTIALS_REVISION] ?: 0
            prefs[Keys.CHAT_CREDENTIALS_REVISION] = currentRev + 1
        }
    }

    override suspend fun setCustomModel(model: String) {
        dataStore.edit { prefs ->
            prefs[Keys.CHAT_CUSTOM_MODEL] = model
        }
    }

    override suspend fun setCustomEndpointUrl(url: String) {
        dataStore.edit { prefs ->
            prefs[Keys.CHAT_CUSTOM_ENDPOINT] = url
        }
    }

    override suspend fun setAutoTitleAndTagging(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.CHAT_AUTO_TITLE_AND_TAGGING] = enabled
        }
    }

    override suspend fun updateSettings(settings: ChatSettings) {
        if (settings.apiKey.isBlank()) {
            secureCredentialStore.remove(CredentialKey.CHAT_API_KEY)
        } else {
            secureCredentialStore.write(CredentialKey.CHAT_API_KEY, settings.apiKey)
        }
        dataStore.edit { prefs ->
            prefs[Keys.CHAT_PROVIDER] = settings.provider.name
            prefs.remove(Keys.CHAT_API_KEY)
            val currentRev = prefs[Keys.CHAT_CREDENTIALS_REVISION] ?: 0
            prefs[Keys.CHAT_CREDENTIALS_REVISION] = currentRev + 1
            prefs[Keys.CHAT_CUSTOM_MODEL] = settings.customModel
            prefs[Keys.CHAT_CUSTOM_ENDPOINT] = settings.customEndpointUrl
            prefs[Keys.CHAT_AUTO_TITLE_AND_TAGGING] = settings.autoTitleAndTagging
        }
    }
}
