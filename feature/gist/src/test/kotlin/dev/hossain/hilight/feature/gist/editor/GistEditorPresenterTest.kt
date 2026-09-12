package dev.hossain.hilight.feature.gist.editor

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.testing.FakeGistRepository
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GistEditorPresenterTest {
    @Test
    fun `initial state for create mode has empty file`() =
        runTest {
            val gistRepository = FakeGistRepository()
            val snippetRepository = FakeSnippetRepository()
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen())

            presenterTestOf({ GistEditorPresenter(GistEditorScreen(), navigator, gistRepository, snippetRepository, settingsRepository) }) {
                val state = awaitItem()
                assertThat(state.gistId).isNull()
                assertThat(state.files).hasSize(1)
                assertThat(state.files.first().filename).isEqualTo("snippet.txt")
                assertThat(state.activeFileIndex).isEqualTo(0)
            }
        }

    @Test
    fun `adding and removing files updates files list`() =
        runTest {
            val gistRepository = FakeGistRepository()
            val snippetRepository = FakeSnippetRepository()
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen())

            presenterTestOf({ GistEditorPresenter(GistEditorScreen(), navigator, gistRepository, snippetRepository, settingsRepository) }) {
                val initial = awaitItem()
                assertThat(initial.files).hasSize(1)

                initial.eventSink(GistEditorEvent.AddFile)
                val addedState = awaitItem()
                assertThat(addedState.files).hasSize(2)
                assertThat(addedState.activeFileIndex).isEqualTo(1)

                addedState.eventSink(GistEditorEvent.RemoveFile(1))
                val removedState = awaitItem()
                assertThat(removedState.files).hasSize(1)
                assertThat(removedState.activeFileIndex).isEqualTo(0)
            }
        }

    @Test
    fun `saving gist with valid content creates gist and pops screen`() =
        runTest {
            val gistRepository = FakeGistRepository()
            val snippetRepository = FakeSnippetRepository()
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen())

            presenterTestOf({ GistEditorPresenter(GistEditorScreen(), navigator, gistRepository, snippetRepository, settingsRepository) }) {
                val initial = awaitItem()

                initial.eventSink(GistEditorEvent.UpdateContent(0, "println(\"hello world\")"))
                val updatedState = awaitItem()

                updatedState.eventSink(GistEditorEvent.SaveClicked)
                val savingState = awaitItem()
                assertThat(savingState.isSaving).isTrue()

                val savedState = awaitItem()
                assertThat(savedState.isSaving).isFalse()

                navigator.awaitPop()
            }
        }

    @Test
    fun `saving gist with all empty files surfaces validation error`() =
        runTest {
            val gistRepository = FakeGistRepository()
            val snippetRepository = FakeSnippetRepository()
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen())

            presenterTestOf({ GistEditorPresenter(GistEditorScreen(), navigator, gistRepository, snippetRepository, settingsRepository) }) {
                val initial = awaitItem()

                initial.eventSink(GistEditorEvent.SaveClicked)
                val errorState = awaitItem()
                assertThat(errorState.errorMessage).isEqualTo("At least one file must contain non-empty code.")
            }
        }

    @Test
    fun `seeding from snippet populates file and description`() =
        runTest {
            val gistRepository = FakeGistRepository()
            val snippet =
                Snippet(
                    id = 100L,
                    title = "Database Migration",
                    code = "val migration = Migration()",
                    language = "kotlin",
                    createdAt = 1700000000000L,
                    updatedAt = 1700000000000L,
                )
            val snippetRepository = FakeSnippetRepository(listOf(snippet))
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen(initialSnippetId = 100L))

            presenterTestOf({
                GistEditorPresenter(
                    screen = GistEditorScreen(initialSnippetId = 100L),
                    navigator = navigator,
                    gistRepository = gistRepository,
                    snippetRepository = snippetRepository,
                    settingsRepository = settingsRepository,
                )
            }) {
                awaitItem() // initial
                val populated = awaitItem() // seeded
                assertThat(populated.description).isEqualTo("Database Migration")
                assertThat(populated.files.first().filename).isEqualTo("Database_Migration.kt")
                assertThat(populated.files.first().content).isEqualTo("val migration = Migration()")
            }
        }

    @Test
    fun `edit mode seeds from existing gist and updates successfully`() =
        runTest {
            val sampleGist =
                Gist(
                    id = "existing-gist",
                    description = "Existing Description",
                    isPublic = true,
                    createdAt = 1700000000000L,
                    updatedAt = 1700000000000L,
                    htmlUrl = "https://gist.github.com/octocat/existing-gist",
                    files = listOf(GistFile(filename = "Main.kt", content = "val x = 1")),
                )
            val gistRepository = FakeGistRepository(initialGists = listOf(sampleGist))
            val snippetRepository = FakeSnippetRepository()
            val settingsRepository = FakeSettingsRepository()
            val navigator = FakeNavigator(root = GistEditorScreen(gistId = "existing-gist"))

            presenterTestOf({
                GistEditorPresenter(
                    screen = GistEditorScreen(gistId = "existing-gist"),
                    navigator = navigator,
                    gistRepository = gistRepository,
                    snippetRepository = snippetRepository,
                    settingsRepository = settingsRepository,
                )
            }) {
                awaitItem() // initial
                val loaded = awaitItem() // seeded
                assertThat(loaded.gistId).isEqualTo("existing-gist")
                assertThat(loaded.description).isEqualTo("Existing Description")
                assertThat(loaded.files.first().filename).isEqualTo("Main.kt")
                assertThat(loaded.files.first().content).isEqualTo("val x = 1")

                loaded.eventSink(GistEditorEvent.UpdateDescription("Updated Description"))
                val updatedDesc = awaitItem()

                updatedDesc.eventSink(GistEditorEvent.SaveClicked)
                val savingState = awaitItem()
                assertThat(savingState.isSaving).isTrue()

                val savedState = awaitItem()
                assertThat(savedState.isSaving).isFalse()

                navigator.awaitPop()
            }
        }
}
