package dev.hossain.hilight.feature.snippetdetail

import com.slack.circuit.runtime.Navigator
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.LanguageAttribution
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetNotificationMessages
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.testing.FakePlaygroundRepository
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

    private fun createPresenter(
        screen: SnippetDetailScreen = SnippetDetailScreen(42L),
        navigator: Navigator = FakeNavigator(screen),
        snippetRepository: SnippetRepository = FakeSnippetRepository(listOf(testSnippet)),
        settingsRepository: SettingsRepository = FakeSettingsRepository(),
        playgroundRepository: PlaygroundRepository =
            FakePlaygroundRepository(
                initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
            ),
    ): SnippetDetailPresenter =
        SnippetDetailPresenter(
            screen = screen,
            navigator = navigator,
            snippetRepository = snippetRepository,
            settingsRepository = settingsRepository,
            playgroundRepository = playgroundRepository,
        )

    @Test
    fun presenter_loads_snippet_and_marks_viewed() =
        runTest {
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val presenter = createPresenter(snippetRepository = snippetRepo)

            presenterTestOf({ presenter.present() }) {
                // Initial emission (snippet is null before flow collects)
                val initial = awaitItem()
                assertTrue(initial.isLoading)

                // Loaded emission
                val loaded = awaitItem()
                assertFalse(loaded.isLoading)
                assertEquals("Bubble Sort", loaded.snippet?.title)
                assertFalse(loaded.snippet!!.isSaved)
                assertTrue(loaded.isPlaygroundSupported)

                // Verify marked viewed
                val stored = snippetRepo.getSnippetSync(42L)
                assertNotNull(stored)
                assertTrue(stored!!.lastViewedAt >= 1000L)
            }
        }

    @Test
    fun presenter_handles_toggle_saved() =
        runTest {
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val presenter = createPresenter(snippetRepository = snippetRepo)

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
            val presenter = createPresenter()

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
            val presenter = createPresenter(navigator = navigator)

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
            val presenter = createPresenter(navigator = navigator)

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
            val presenter = createPresenter()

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
            val presenter = createPresenter(navigator = navigator, snippetRepository = snippetRepo)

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
            val presenter = createPresenter(navigator = navigator)

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.NavigateBack)
                navigator.awaitPop()
            }
        }

    @Test
    fun presenter_askAi_navigatesToChatScreenWithSnippetContext() =
        runTest {
            val navigator = FakeNavigator(SnippetDetailScreen(42L))
            val presenter = createPresenter(navigator = navigator)

            presenterTestOf({ presenter.present() }) {
                awaitItem()
                val loaded = awaitItem()

                loaded.eventSink(SnippetDetailEvent.AskAi)
                val nextScreen = navigator.awaitNextScreen() as ChatScreen
                assertEquals(testSnippet.code, nextScreen.initialCode)
                assertEquals(testSnippet.language, nextScreen.initialLanguage)
                assertEquals(testSnippet.title, nextScreen.initialTitle)
            }
        }

    @Test
    fun presenter_executes_code_and_updates_output_state() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )
            playgroundRepo.executionResult =
                PlaygroundExecutionResult.Success(
                    output = "42",
                    isCached = true,
                    executionTimeMs = 15,
                )
            val presenter = createPresenter(playgroundRepository = playgroundRepo)

            presenterTestOf({ presenter.present() }) {
                awaitItem() // initial
                val loaded = awaitItem()
                assertTrue(loaded.isPlaygroundSupported)
                assertFalse(loaded.showOutputSheet)
                assertFalse(loaded.isExecutingCode)

                loaded.eventSink(SnippetDetailEvent.RunCode(bypassCache = true))

                // Consume intermediate emissions until completion
                var state = awaitItem()
                while (state.isExecutingCode || state.executionResult == null) {
                    state = awaitItem()
                }

                assertTrue(state.showOutputSheet)
                assertFalse(state.isExecutingCode)
                assertNotNull(state.executionResult)
                assertTrue(state.executionResult is PlaygroundExecutionResult.Success)
                assertEquals("42", (state.executionResult as PlaygroundExecutionResult.Success).output)

                assertEquals(testSnippet.code, playgroundRepo.lastExecutedCode)
                assertEquals("kotlin", playgroundRepo.lastExecutedLanguage)
                assertTrue(playgroundRepo.lastBypassCache)

                // Dismiss sheet
                state.eventSink(SnippetDetailEvent.DismissOutputSheet)
                val dismissedState = awaitItem()
                assertFalse(dismissedState.showOutputSheet)
            }
        }

    @Test
    fun presenter_offline_surfaces_snackbar_and_does_not_open_sheet() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )
            playgroundRepo.isOnline = false
            val presenter = createPresenter(playgroundRepository = playgroundRepo)

            presenterTestOf({ presenter.present() }) {
                awaitItem() // initial
                val loaded = awaitItem()
                assertFalse(loaded.showOutputSheet)
                assertNull(loaded.snackbarMessage)

                loaded.eventSink(SnippetDetailEvent.RunCode())

                val offlineState = awaitItem()
                assertFalse(offlineState.showOutputSheet)
                assertFalse(offlineState.isExecutingCode)
                assertNotNull(offlineState.snackbarMessage)
                assertTrue(offlineState.snackbarMessage!!.contains("offline"))
            }
        }

    @Test
    fun presenter_when_playground_disabled_in_settings_isPlaygroundSupported_is_false() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = false, hasAcceptedDisclaimer = false),
                )
            val presenter = createPresenter(playgroundRepository = playgroundRepo)

            presenterTestOf({ presenter.present() }) {
                awaitItem() // initial
                val loaded = awaitItem()
                assertFalse(loaded.isPlaygroundSupported)
            }
        }

    @Test
    fun presenter_with_dynamically_discovered_language_supports_playground() =
        runTest {
            val rubySnippet = testSnippet.copy(language = "ruby")
            val snippetRepo = FakeSnippetRepository(listOf(rubySnippet))
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                ).apply {
                    attributions =
                        PlaygroundAttributions(
                            service = PlaygroundAttributions.DEFAULT_ATTRIBUTIONS.service,
                            attributions =
                                listOf(
                                    LanguageAttribution(
                                        language = "ruby",
                                        name = "Ruby",
                                        aliases = listOf("rb"),
                                        upstreamService = "Ruby Playground",
                                        upstreamUrl = "https://play.ruby-lang.org/",
                                        repositoryUrl = "https://github.com/ruby/ruby",
                                        maintainer = "Ruby Community",
                                        license = "BSD-2-Clause",
                                        attributionNotice = "Ruby code execution powered by Ruby Playground.",
                                    ),
                                ),
                        )
                }
            val presenter = createPresenter(snippetRepository = snippetRepo, playgroundRepository = playgroundRepo)

            presenterTestOf({ presenter.present() }) {
                awaitItem() // initial
                val loaded = awaitItem()
                assertTrue(loaded.isPlaygroundSupported)
                assertEquals("Ruby code execution powered by Ruby Playground.", loaded.attributionNotice)
            }
        }
}
