package dev.hossain.hilight.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private lateinit var repository: GitHubAuthRepository
    private lateinit var dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>

    @Before
    fun setup() {
        dataStore =
            PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { tmpFolder.newFile("github_auth_test.preferences_pb") },
            )
        repository = GitHubAuthRepositoryImpl(dataStore)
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
    fun saveAuth_persistsTokenAndUser() =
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
            }
        }

    @Test
    fun clearAuth_resetsToUnauthenticated() =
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
            }
        }
}
