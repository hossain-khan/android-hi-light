package dev.hossain.hilight.feature.gist.detail

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.testing.FakeGistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GistDetailPresenterTest {
    private val sampleGist =
        Gist(
            id = "gist-123",
            description = "Multi-file utility",
            isPublic = true,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            htmlUrl = "https://gist.github.com/octocat/gist-123",
            files =
                listOf(
                    GistFile(filename = "Main.kt", language = "Kotlin", content = "fun main() {}"),
                    GistFile(filename = "Util.kt", language = "Kotlin", content = "fun util() {}"),
                ),
        )

    @Test
    fun `loads gist and provides initial state`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem() // initial null state
                val state = awaitItem() // populated state
                assertThat(state.gistId).isEqualTo("gist-123")
                assertThat(state.gist?.displayTitle).isEqualTo("Multi-file utility")
                assertThat(state.selectedFileIndex).isEqualTo(0)
            }
        }

    @Test
    fun `switching active file index updates state`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val initial = awaitItem()
                assertThat(initial.selectedFileIndex).isEqualTo(0)

                initial.eventSink(GistDetailEvent.SelectFile(1))
                val updated = awaitItem()
                assertThat(updated.selectedFileIndex).isEqualTo(1)
            }
        }

    @Test
    fun `importing active file updates message`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val initial = awaitItem()

                initial.eventSink(GistDetailEvent.ImportActiveFileToNotebook)
                val importingState = awaitItem()
                assertThat(importingState.isImporting).isTrue()

                val completedState = awaitItem()
                assertThat(completedState.isImporting).isFalse()
                assertThat(completedState.message).contains("Imported")
            }
        }

    @Test
    fun `importing all files updates message`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val initial = awaitItem()

                initial.eventSink(GistDetailEvent.ImportAllFilesToNotebook)
                val importingState = awaitItem()
                assertThat(importingState.isImporting).isTrue()

                val completedState = awaitItem()
                assertThat(completedState.isImporting).isFalse()
                assertThat(completedState.message).contains("Imported 1 snippets")
            }
        }

    @Test
    fun `clicking edit navigates to GistEditorScreen`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val state = awaitItem()
                state.eventSink(GistDetailEvent.EditGistClicked)

                assertThat(navigator.awaitNextScreen()).isEqualTo(GistEditorScreen(gistId = "gist-123"))
            }
        }

    @Test
    fun `deleting gist calls repository and pops screen`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val state = awaitItem()
                state.eventSink(GistDetailEvent.DeleteGistClicked)

                val deletingState = awaitItem()
                assertThat(deletingState.isDeleting).isTrue()

                val deletedState = awaitItem()
                assertThat(deletedState.isDeleting).isFalse()

                navigator.awaitPop()
            }
        }

    @Test
    fun `clicking navigate back pops screen`() =
        runTest {
            val repository = FakeGistRepository(initialGists = listOf(sampleGist))
            val navigator = FakeNavigator(root = GistDetailScreen("gist-123"))

            presenterTestOf({ GistDetailPresenter(GistDetailScreen("gist-123"), navigator, repository) }) {
                awaitItem()
                val state = awaitItem()
                state.eventSink(GistDetailEvent.NavigateBack)

                navigator.awaitPop()
            }
        }
}
