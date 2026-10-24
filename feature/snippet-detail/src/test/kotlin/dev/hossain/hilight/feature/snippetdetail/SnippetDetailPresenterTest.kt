package dev.hossain.hilight.feature.snippetdetail

import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetNotificationMessages
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnippetDetailPresenterTest {
    private val testSnippet =
        Snippet(
            id = 42L,
            title = "Bubble Sort",
            code = "fun bubbleSort() {}",
            language = "kotlin",
            tags = listOf(Tag(name = "sorting")),
            isSaved = false,
            createdAt = 1000L,
            updatedAt = 1000L,
            lastViewedAt = 1000L,
        )

    @Test
    fun presenter_loads_snippet_and_marks_viewed() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                // Initial emission (snippet is null before flow collects)
                val initial = awaitItem()
                assertTrue(initial.isLoading)

                // Loaded emission
                val loaded = awaitItem()
                assertFalse(loaded.isLoading)
                assertEquals("Bubble Sort", loaded.snippet?.title)
                assertFalse(loaded.snippet!!.isSaved)

                // Verify marked viewed
                val stored = snippetRepo.getSnippetSync(42L)
                assertNotNull(stored)
                assertTrue(stored!!.lastViewedAt >= 1000L)
            }
        }

    @Test
    fun presenter_handles_toggle_saved() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // initial
                val loaded = awaitItem()
                assertFalse(loaded.snippet!!.isSaved)

                loaded.eventSink(SnippetDetailEvent.ToggleSaved)
                val toggled = awaitItem()
                assertTrue(toggled.snippet!!.isSaved)
                assertEquals("Snippet saved to notebook", toggled.snackbarMessage)
                assertNull(toggled.snackbarActionLabel)

                // Verify persisted in repo
                val inRepo = snippetRepo.getSnippetSync(42L)
                assertTrue(inRepo!!.isSaved)

                // Toggle back to unsaved (recents)
                toggled.eventSink(SnippetDetailEvent.ToggleSaved)
                val unsaved = awaitItem()
                assertFalse(unsaved.snippet!!.isSaved)
                assertEquals(SnippetNotificationMessages.MOVED_TO_RECENTS, unsaved.snackbarMessage)
                assertEquals("Undo", unsaved.snackbarActionLabel)

                // Test Undo
                unsaved.eventSink(SnippetDetailEvent.UndoToggleSaved)
                val restored = awaitItem()
                assertTrue(restored.snippet!!.isSaved)
                assertNull(restored.snackbarMessage)
                assertTrue(snippetRepo.getSnippetSync(42L)!!.isSaved)
            }
        }

    @Test
    fun presenter_shows_explanation_on_recent_badge_clicked() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()
                loaded.eventSink(SnippetDetailEvent.RecentBadgeClicked)
                val state = awaitItem()
                assertEquals(
                    SnippetNotificationMessages.RECENTS_EXPLANATION,
                    state.snackbarMessage,
                )
                assertNull(state.snackbarActionLabel)
            }
        }

    @Test
    fun presenter_navigates_to_editor() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.EditSnippet)
                assertEquals(SnippetEditorScreen(id = 42L), navigator.awaitNextScreen())
            }
        }

    @Test
    fun presenter_navigates_to_gist_editor_for_export() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.ExportToGist)
                assertEquals(GistEditorScreen(initialSnippetId = 42L), navigator.awaitNextScreen())
            }
        }

    @Test
    fun presenter_shows_and_dismisses_delete_dialog() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()
                assertFalse(loaded.showDeleteConfirmation)

                loaded.eventSink(SnippetDetailEvent.RequestDelete)
                val confirming = awaitItem()
                assertTrue(confirming.showDeleteConfirmation)

                confirming.eventSink(SnippetDetailEvent.DismissDeleteDialog)
                val dismissed = awaitItem()
                assertFalse(dismissed.showDeleteConfirmation)
            }
        }

    @Test
    fun presenter_confirms_delete_and_pops_navigation() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.ConfirmDelete)
                val afterDelete = awaitItem()
                assertFalse(afterDelete.showDeleteConfirmation)

                navigator.awaitPop()
                assertNull(snippetRepo.getSnippetSync(42L))
            }
        }

    @Test
    fun presenter_handles_back_navigation() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.NavigateBack)
                navigator.awaitPop()
            }
        }

    @Test
    fun presenter_handles_language_auto_detected() =
        runTest {
            val unassignedSnippet =
                testSnippet.copy(
                    id = 43L,
                    language = null,
                    detectedLanguage = null,
                )
            val navigator = FakeNavigator(SnippetDetailScreen(43L))
            val snippetRepo = FakeSnippetRepository(listOf(unassignedSnippet))
            val settingsRepo = FakeSettingsRepository()
            val presenter =
                SnippetDetailPresenter(
                    screen = SnippetDetailScreen(43L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // loading
                val loaded = awaitItem()
                val loadedSnippet = checkNotNull(loaded.snippet)
                assertNull(loadedSnippet.language)
                assertNull(loadedSnippet.detectedLanguage)

                loaded.eventSink(SnippetDetailEvent.LanguageAutoDetected("kotlin"))
                val updated = awaitItem()
                val updatedSnippet = checkNotNull(updated.snippet)
                assertEquals("kotlin", updatedSnippet.detectedLanguage)

                val stored = checkNotNull(snippetRepo.getSnippetSync(43L))
                assertEquals("kotlin", stored.detectedLanguage)
            }
        }
}
