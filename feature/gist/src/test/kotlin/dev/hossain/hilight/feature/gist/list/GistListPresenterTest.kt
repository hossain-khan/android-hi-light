package dev.hossain.hilight.feature.gist.list

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.hossain.hilight.core.testing.FakeGistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GistListPresenterTest {
    private val sampleGist1 =
        Gist(
            id = "gist-1",
            description = "Kotlin Coroutines Demo",
            isPublic = true,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            htmlUrl = "https://gist.github.com/octocat/gist-1",
            files = listOf(GistFile(filename = "Coroutines.kt", language = "Kotlin")),
        )

    private val sampleGist2 =
        Gist(
            id = "gist-2",
            description = "Secret API Config",
            isPublic = false,
            createdAt = 1700001000000L,
            updatedAt = 1700001000000L,
            htmlUrl = "https://gist.github.com/octocat/gist-2",
            files = listOf(GistFile(filename = "config.json", language = "JSON")),
        )

    @Test
    fun `initial state when unauthenticated reflects isAuthenticated false`() =
        runTest {
            val repository = FakeGistRepository(initialAuthState = GitHubAuthState.Unauthenticated)
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                val state = awaitItem()
                assertThat(state.authState.isAuthenticated).isFalse()
                assertThat(state.gists).isEmpty()
            }
        }

    @Test
    fun `clicking connect account navigates to GitHubAuthScreen`() =
        runTest {
            val repository = FakeGistRepository(initialAuthState = GitHubAuthState.Unauthenticated)
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                val state = awaitItem()
                state.eventSink(GistListEvent.ConnectAccountClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(GitHubAuthScreen)
            }
        }

    @Test
    fun `authenticated state emits gists list`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "token",
                            user = GitHubUser(login = "octocat"),
                        ),
                    initialGists = listOf(sampleGist1, sampleGist2),
                )
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                assertThat(state.authState.isAuthenticated).isTrue()
                assertThat(state.gists).hasSize(2)
            }
        }

    @Test
    fun `filtering by public or secret filters displayed gists`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "token",
                            user = GitHubUser(login = "octocat"),
                        ),
                    initialGists = listOf(sampleGist1, sampleGist2),
                )
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                awaitItem() // initial
                val initial = awaitItem() // populated
                assertThat(initial.gists).hasSize(2)

                initial.eventSink(GistListEvent.SelectFilter(GistFilter.PUBLIC))
                val publicState = awaitItem()
                assertThat(publicState.gists).containsExactly(sampleGist1)

                publicState.eventSink(GistListEvent.SelectFilter(GistFilter.SECRET))
                val secretState = awaitItem()
                assertThat(secretState.gists).containsExactly(sampleGist2)
            }
        }

    @Test
    fun `search query filters displayed gists`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "token",
                            user = GitHubUser(login = "octocat"),
                        ),
                    initialGists = listOf(sampleGist1, sampleGist2),
                )
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                awaitItem() // initial
                val initial = awaitItem() // populated

                initial.eventSink(GistListEvent.UpdateSearchQuery("Coroutines"))
                val searchedState = awaitItem()
                assertThat(searchedState.gists).containsExactly(sampleGist1)
            }
        }

    @Test
    fun `clicking gist navigates to GistDetailScreen`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "token",
                            user = GitHubUser(login = "octocat"),
                        ),
                    initialGists = listOf(sampleGist1),
                )
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(GistListEvent.GistClicked("gist-1"))
                assertThat(navigator.awaitNextScreen()).isEqualTo(GistDetailScreen("gist-1"))
            }
        }

    @Test
    fun `clicking create navigates to GistEditorScreen`() =
        runTest {
            val repository =
                FakeGistRepository(
                    initialAuthState =
                        GitHubAuthState(
                            isAuthenticated = true,
                            token = "token",
                            user = GitHubUser(login = "octocat"),
                        ),
                )
            val navigator = FakeNavigator(root = GistListScreen)

            presenterTestOf({ GistListPresenter(navigator, repository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(GistListEvent.CreateGistClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(GistEditorScreen())
            }
        }
}
