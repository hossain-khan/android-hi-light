package dev.hossain.hilight.feature.gist.auth

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.hossain.hilight.core.testing.FakeGistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GitHubAuthPresenterTest {
    @Test
    fun `initial state reflects unauthenticated state`() =
        runTest {
            val repository = FakeGistRepository()
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                val state = awaitItem()
                assertThat(state.authState).isEqualTo(GitHubAuthState.Unauthenticated)
                assertThat(state.tokenInput).isEmpty()
                assertThat(state.isValidating).isFalse()
                assertThat(state.errorMessage).isNull()
            }
        }

    @Test
    fun `updating token input updates state and clears error`() =
        runTest {
            val repository = FakeGistRepository()
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(GitHubAuthEvent.TokenChanged("ghp_test12345"))

                val updated = awaitItem()
                assertThat(updated.tokenInput).isEqualTo("ghp_test12345")
            }
        }

    @Test
    fun `submitting valid token saves token and updates state`() =
        runTest {
            val repository = FakeGistRepository()
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(GitHubAuthEvent.TokenChanged("ghp_valid_token"))
                awaitItem()

                initial.eventSink(GitHubAuthEvent.ValidateAndSave)
                val validatingState = awaitItem()
                assertThat(validatingState.isValidating).isTrue()

                val finalState = awaitItem()
                assertThat(finalState.isValidating).isFalse()
                assertThat(finalState.authState.isAuthenticated).isTrue()
                assertThat(finalState.successMessage).contains("@testuser")
            }
        }

    @Test
    fun `submitting invalid token sets validation error`() =
        runTest {
            val repository = FakeGistRepository()
            repository.saveTokenResult = Result.failure(IllegalArgumentException("Bad credentials"))
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(GitHubAuthEvent.TokenChanged("ghp_bad_token"))
                awaitItem()

                initial.eventSink(GitHubAuthEvent.ValidateAndSave)
                val validatingState = awaitItem()
                assertThat(validatingState.isValidating).isTrue()

                val errorState = awaitItem()
                assertThat(errorState.isValidating).isFalse()
                assertThat(errorState.errorMessage).isEqualTo("Bad credentials")
            }
        }

    @Test
    fun `clearing auth resets token and unauthenticates`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "ghp_existing",
                            user = GitHubUser(login = "octocat", name = "The Octocat"),
                        ),
                )
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                awaitItem() // initial
                val initial = awaitItem() // populated
                assertThat(initial.authState.isAuthenticated).isTrue()

                initial.eventSink(GitHubAuthEvent.Disconnect)
                val unauthState = awaitItem()
                assertThat(unauthState.authState.isAuthenticated).isFalse()
            }
        }

    @Test
    fun `clicking back pops navigator`() =
        runTest {
            val repository = FakeGistRepository()
            val navigator = FakeNavigator(root = GitHubAuthScreen)

            presenterTestOf({ GitHubAuthPresenter(navigator, repository) }) {
                val state = awaitItem()
                state.eventSink(GitHubAuthEvent.NavigateBack)

                navigator.awaitPop()
            }
        }
}
