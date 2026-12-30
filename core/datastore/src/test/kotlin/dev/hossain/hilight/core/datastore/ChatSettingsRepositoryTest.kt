package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ChatSettingsRepositoryTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var secureCredentialStore: InMemorySecureCredentialStore
    private lateinit var repository: ChatSettingsRepository
    private lateinit var dataStore: DataStore<Preferences>

    @Before
    fun setup() {
        dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("chat_settings_test.preferences_pb") },
            )
        secureCredentialStore = InMemorySecureCredentialStore()
        repository = ChatSettingsRepositoryImpl(dataStore, secureCredentialStore)
    }

    @Test
    fun defaultSettings_hasEmptyApiKeyAndDefaultProvider() =
        testScope.runTest {
            repository.settings.test {
                val settings = awaitItem()
                assertThat(settings.provider).isEqualTo(ChatProvider.CLOUDFLARE_DEMO)
                assertThat(settings.apiKey).isEmpty()
                assertThat(settings.autoTitleAndTagging).isTrue()
            }
        }

    @Test
    fun setAutoTitleAndTagging_persistsUpdatedFlag() =
        testScope.runTest {
            repository.settings.test {
                assertThat(awaitItem().autoTitleAndTagging).isTrue()

                repository.setAutoTitleAndTagging(false)

                assertThat(awaitItem().autoTitleAndTagging).isFalse()
            }
        }

    @Test
    fun setApiKey_persistsInSecureStoreAndNotInDataStore() =
        testScope.runTest {
            repository.settings.test {
                assertThat(awaitItem().apiKey).isEmpty()

                repository.setApiKey("sk-ai-secret-key-12345")

                val updated = awaitItem()
                // Active provider defaults to CLOUDFLARE_DEMO, so legacy setApiKey targets OpenRouter
                assertThat(updated.apiKeyFor(ChatProvider.OPENROUTER_BYOK)).isEqualTo("sk-ai-secret-key-12345")
                assertThat(updated.apiKeyFor(ChatProvider.OPENCODE_BYOK)).isEmpty()

                // Verify secret is in SecureCredentialStore under per-provider key
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY_OPENROUTER))
                    .isEqualTo("sk-ai-secret-key-12345")
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY)).isNull()

                // Verify secret is NOT stored in DataStore
                val rawPrefs = dataStore.data.first()
                val legacyKey = stringPreferencesKey("chat_api_key")
                assertThat(rawPrefs[legacyKey]).isNull()
            }
        }

    @Test
    fun setProviderApiKey_keepsKeysIsolatedPerProvider() =
        testScope.runTest {
            repository.setProvider(ChatProvider.OPENROUTER_BYOK)
            repository.setProviderApiKey(ChatProvider.OPENROUTER_BYOK, "sk-or-key")
            repository.setProviderApiKey(ChatProvider.OPENCODE_BYOK, "opencode-key")

            val openRouterSettings = repository.settings.first()
            assertThat(openRouterSettings.apiKey).isEqualTo("sk-or-key")
            assertThat(openRouterSettings.apiKeyFor(ChatProvider.OPENROUTER_BYOK)).isEqualTo("sk-or-key")
            assertThat(openRouterSettings.apiKeyFor(ChatProvider.OPENCODE_BYOK)).isEqualTo("opencode-key")
            assertThat(openRouterSettings.apiKeyFor(ChatProvider.CUSTOM)).isEmpty()

            repository.setProvider(ChatProvider.OPENCODE_BYOK)
            val openCodeSettings = repository.settings.first()
            assertThat(openCodeSettings.apiKey).isEqualTo("opencode-key")
        }

    @Test
    fun setApiKey_blank_removesFromSecureStore() =
        testScope.runTest {
            repository.setProvider(ChatProvider.OPENROUTER_BYOK)
            repository.setApiKey("sk-valid-key")
            assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY_OPENROUTER)).isEqualTo("sk-valid-key")

            repository.settings.test {
                assertThat(awaitItem().apiKey).isEqualTo("sk-valid-key")

                repository.setApiKey("")

                val updated = awaitItem()
                assertThat(updated.apiKey).isEmpty()
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY_OPENROUTER)).isNull()
            }
        }

    @Test
    fun updateSettings_persistsConfigInDataStoreAndApiKeyInSecureStore() =
        testScope.runTest {
            val customSettings =
                ChatSettings(
                    provider = ChatProvider.OPENROUTER_BYOK,
                    apiKey = "sk-or-secret-token",
                    customModel = "anthropic/claude-3-opus",
                    customEndpointUrl = "https://openrouter.ai/api/v1",
                )

            repository.settings.test {
                awaitItem() // initial

                repository.updateSettings(customSettings)

                val updated = awaitItem()
                assertThat(updated.provider).isEqualTo(ChatProvider.OPENROUTER_BYOK)
                assertThat(updated.apiKey).isEqualTo("sk-or-secret-token")
                assertThat(updated.customModel).isEqualTo("anthropic/claude-3-opus")
                assertThat(updated.customEndpointUrl).isEqualTo("https://openrouter.ai/api/v1")

                // Verify secret in per-provider secure store key
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY_OPENROUTER)).isEqualTo("sk-or-secret-token")
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY)).isNull()

                // Verify secret NOT in DataStore, but non-sensitive settings ARE in DataStore
                val rawPrefs = dataStore.data.first()
                val legacyApiKey = stringPreferencesKey("chat_api_key")
                val providerKey = stringPreferencesKey("chat_provider")
                val modelKey = stringPreferencesKey("chat_custom_model")
                val endpointKey = stringPreferencesKey("chat_custom_endpoint")

                assertThat(rawPrefs[legacyApiKey]).isNull()
                assertThat(rawPrefs[providerKey]).isEqualTo(ChatProvider.OPENROUTER_BYOK.name)
                assertThat(rawPrefs[modelKey]).isEqualTo("anthropic/claude-3-opus")
                assertThat(rawPrefs[endpointKey]).isEqualTo("https://openrouter.ai/api/v1")
            }
        }

    @Test
    fun legacyPlaintextApiKey_migratesToSecureStoreAndDeletesFromDataStore() =
        testScope.runTest {
            val legacyKey = stringPreferencesKey("chat_api_key")
            val providerKey = stringPreferencesKey("chat_provider")

            // Seed legacy plaintext key into DataStore
            dataStore.edit { prefs ->
                prefs[legacyKey] = "sk-legacy-plaintext-key"
                prefs[providerKey] = ChatProvider.CUSTOM.name
            }

            // Verify secure store starts empty
            assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY)).isNull()

            // When settings is collected, migration triggers
            repository.settings.test {
                val settings = awaitItem()
                assertThat(settings.provider).isEqualTo(ChatProvider.CUSTOM)
                assertThat(settings.apiKey).isEqualTo("sk-legacy-plaintext-key")

                // After migration deletes the legacy key from DataStore, second emission confirms state from secure store
                val migratedSettings = awaitItem()
                assertThat(migratedSettings.provider).isEqualTo(ChatProvider.CUSTOM)
                assertThat(migratedSettings.apiKey).isEqualTo("sk-legacy-plaintext-key")

                // Verify key was moved to per-provider SecureCredentialStore key and legacy key cleared
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY_CUSTOM))
                    .isEqualTo("sk-legacy-plaintext-key")
                assertThat(secureCredentialStore.read(CredentialKey.CHAT_API_KEY)).isNull()

                // Verify plaintext key was deleted from DataStore
                val rawPrefs = dataStore.data.first()
                assertThat(rawPrefs[legacyKey]).isNull()
            }
        }
}
