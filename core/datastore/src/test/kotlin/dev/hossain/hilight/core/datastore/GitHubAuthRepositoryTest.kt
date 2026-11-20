package dev.hossain.hilight.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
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
class GitHubAuthRepositoryTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var secureCredentialStore: InMemorySecureCredentialStore
    private lateinit var repository: GitHubAuthRepository
    private lateinit var dataStore: DataStore<Preferences>

    @Before
    fun setup() {
        dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("github_auth_test.preferences_pb") },
            )
        secureCredentialStore = InMemorySecureCredentialStore()
        repository = GitHubAuthRepositoryImpl(dataStore, secureCredentialStore)
    }

    @Test
    fun defaultState_isUnauthenticated() =
        testScope.runTest {
            repository.authState.test {
                val state = awaitItem()
                assertThat(state.isAuthenticated).isFalse()
                assertThat(state.token).isNull()
                assertThat(state.user).isNull()
            }
        }

    @Test
    fun saveAuth_persistsTokenInSecureStoreAndNotInDataStore() =
        testScope.runTest {
            val user =
                GitHubUser(
                    login = "octocat",
                    name = "The Octocat",
                    avatarUrl = "https://github.com/octocat.png",
                    publicGists = 10,
                    totalPrivateGists = 3,
                )

            repository.authState.test {
                assertThat(awaitItem()).isEqualTo(GitHubAuthState.Unauthenticated)

                repository.saveAuth("ghp_test_token_123", user)

                val updated = awaitItem()
                assertThat(updated.isAuthenticated).isTrue()
                assertThat(updated.token).isEqualTo("ghp_test_token_123")
                assertThat(updated.user?.login).isEqualTo("octocat")
                assertThat(updated.user?.name).isEqualTo("The Octocat")
                assertThat(updated.user?.publicGists).isEqualTo(10)
                assertThat(updated.user?.totalPrivateGists).isEqualTo(3)

                // Verify token is in SecureCredentialStore
                assertThat(secureCredentialStore.read(CredentialKey.GITHUB_TOKEN)).isEqualTo("ghp_test_token_123")

                // Verify token is NOT stored as plaintext in DataStore
                val rawPrefs = dataStore.data.first()
                val legacyTokenKey = stringPreferencesKey("github_token")
                assertThat(rawPrefs[legacyTokenKey]).isNull()
            }
        }

    @Test
    fun clearAuth_resetsToUnauthenticatedAndRemovesFromSecureStore() =
        testScope.runTest {
            val user =
                GitHubUser(
                    login = "octocat",
                    name = "The Octocat",
                    avatarUrl = "https://github.com/octocat.png",
                )

            repository.saveAuth("ghp_test_token", user)

            repository.authState.test {
                val initial = awaitItem()
                assertThat(initial.isAuthenticated).isTrue()

                repository.clearAuth()

                val cleared = awaitItem()
                assertThat(cleared.isAuthenticated).isFalse()
                assertThat(cleared.token).isNull()
                assertThat(cleared.user).isNull()

                // Verify removed from SecureCredentialStore
                assertThat(secureCredentialStore.read(CredentialKey.GITHUB_TOKEN)).isNull()
            }
        }

    @Test
    fun legacyPlaintextToken_migratesToSecureStoreAndDeletesFromDataStore() =
        testScope.runTest {
            val legacyTokenKey = stringPreferencesKey("github_token")
            val loginKey = stringPreferencesKey("github_login")

            // Seed legacy plaintext token into DataStore
            dataStore.edit { prefs ->
                prefs[legacyTokenKey] = "ghp_legacy_plaintext_secret"
                prefs[loginKey] = "legacy_user"
            }

            // Verify secure store starts empty
            assertThat(secureCredentialStore.read(CredentialKey.GITHUB_TOKEN)).isNull()

            // When authState is read, migration triggers
            repository.authState.test {
                val state = awaitItem()
                assertThat(state.isAuthenticated).isTrue()
                assertThat(state.token).isEqualTo("ghp_legacy_plaintext_secret")
                assertThat(state.user?.login).isEqualTo("legacy_user")

                // After migration deletes the legacy key from DataStore, second emission confirms state from secure store
                val migratedState = awaitItem()
                assertThat(migratedState.isAuthenticated).isTrue()
                assertThat(migratedState.token).isEqualTo("ghp_legacy_plaintext_secret")

                // Verify token was copied to SecureCredentialStore
                assertThat(secureCredentialStore.read(CredentialKey.GITHUB_TOKEN))
                    .isEqualTo("ghp_legacy_plaintext_secret")

                // Verify plaintext token was removed from DataStore
                val rawPrefs = dataStore.data.first()
                assertThat(rawPrefs[legacyTokenKey]).isNull()
            }
        }

    @Test
    fun updateGistCounts_updatesCountsAndEmitsNewState() =
        testScope.runTest {
            val user =
                GitHubUser(
                    login = "octocat",
                    name = "The Octocat",
                    publicGists = 2,
                    totalPrivateGists = 0,
                )
            repository.saveAuth("ghp_secret_token", user)

            repository.updateGistCounts(publicGists = 2, totalPrivateGists = 3)

            repository.authState.test {
                val state = awaitItem()
                assertThat(state.isAuthenticated).isTrue()
                assertThat(state.user?.publicGists).isEqualTo(2)
                assertThat(state.user?.totalPrivateGists).isEqualTo(3)
            }
        }
}
