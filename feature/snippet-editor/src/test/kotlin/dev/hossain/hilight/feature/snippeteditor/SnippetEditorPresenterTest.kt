package dev.hossain.hilight.feature.snippeteditor

import com.slack.circuit.runtime.Navigator
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.ChatScreen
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

class SnippetEditorPresenterTest {
    private val settingsRepository = FakeSettingsRepository()
    private val testSnippet =
        Snippet(
            id = 42L,
            title = "Existing Algorithm",
            code = "fun solve() = 42",
            language = "kotlin",
            tags = listOf(Tag(name = "math"), Tag(name = "puzzle")),
            isSaved = true,
            createdAt = 1000L,
            updatedAt = 1000L,
            lastViewedAt = 1000L,
        )

    private fun createPresenter(
        screen: SnippetEditorScreen = SnippetEditorScreen(),
        navigator: Navigator = FakeNavigator(screen),
        snippetRepository: SnippetRepository = FakeSnippetRepository(),
        settingsRepository: SettingsRepository = this.settingsRepository,
        playgroundRepository: PlaygroundRepository = FakePlaygroundRepository(),
    ): SnippetEditorPresenter =
        SnippetEditorPresenter(
            screen = screen,
            navigator = navigator,
            snippetRepository = snippetRepository,
            settingsRepository = settingsRepository,
            playgroundRepository = playgroundRepository,
        )

    @Test
    fun editor_opened_on_existing_snippet_starts_clean_and_loads_content() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen(id = 42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                // Initial state before load
                val initial = awaitItem()
                assertTrue(initial.isLoading)

                // Loaded state
                val loaded = awaitItem()
                assertFalse(loaded.isLoading)
                assertEquals("Existing Algorithm", loaded.title)
                assertEquals("fun solve() = 42", loaded.code)
                assertEquals("kotlin", loaded.language)
                assertEquals(listOf("math", "puzzle"), loaded.tags)
                assertFalse("Editor opened on existing snippet must start clean", loaded.isDirty)
            }
        }

    @Test
    fun editor_with_seed_code_starts_dirty() =
        runTest {
            val seed = "val x = 123"
            val navigator = FakeNavigator(SnippetEditorScreen(seedCode = seed))
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(seedCode = seed),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val state = awaitItem()
                assertEquals(seed, state.code)
                assertTrue("Editor with seedCode must start dirty", state.isDirty)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun language_selection_updates_language_and_dismisses_picker() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                assertEquals("plaintext", initial.language)
                assertFalse(initial.showLanguagePicker)

                initial.eventSink(SnippetEditorEvent.OpenLanguagePicker)
                val pickerOpen = awaitItem()
                assertTrue(pickerOpen.showLanguagePicker)

                pickerOpen.eventSink(SnippetEditorEvent.LanguageSelected("kotlin"))
                val languageSelected = awaitItem()
                assertEquals("kotlin", languageSelected.language)
                assertFalse(languageSelected.showLanguagePicker)
            }
        }

    @Test
    fun dismiss_language_picker_hides_picker() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                initial.eventSink(SnippetEditorEvent.OpenLanguagePicker)
                val pickerOpen = awaitItem()
                assertTrue(pickerOpen.showLanguagePicker)

                pickerOpen.eventSink(SnippetEditorEvent.DismissLanguagePicker)
                val pickerDismissed = awaitItem()
                assertFalse(pickerDismissed.showLanguagePicker)
            }
        }

    @Test
    fun save_on_existing_snippet_updates_repository_and_pops() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen(id = 42L))
            val snippetRepo = FakeSnippetRepository(listOf(testSnippet))
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 42L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // Loading
                val loaded = awaitItem()

                loaded.eventSink(SnippetEditorEvent.TitleChanged("Updated Title"))
                val stateWithTitle = awaitItem()
                assertEquals("Updated Title", stateWithTitle.title)
                assertTrue(stateWithTitle.isDirty)

                stateWithTitle.eventSink(SnippetEditorEvent.SaveSnippet)
                awaitItem() // Saving state

                navigator.awaitPop()
                val updated = snippetRepo.getSnippetSync(42L)
                assertNotNull(updated)
                assertEquals("Updated Title", updated?.title)
            }
        }

    @Test
    fun save_on_new_snippet_persists_draft_and_pops() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                assertFalse(initial.isDirty)

                initial.eventSink(SnippetEditorEvent.TitleChanged("My New Snippet"))
                val afterTitle = awaitItem()
                assertTrue(afterTitle.isDirty)

                afterTitle.eventSink(SnippetEditorEvent.CodeChanged("console.log('hi');"))
                val afterCode = awaitItem()

                afterCode.eventSink(SnippetEditorEvent.LanguageSelected("javascript"))
                val afterLang = awaitItem()

                afterLang.eventSink(SnippetEditorEvent.AddTag("web"))
                val afterTag = awaitItem()

                afterTag.eventSink(SnippetEditorEvent.SaveSnippet)
                awaitItem() // Saving

                navigator.awaitPop()
            }
        }

    @Test
    fun navigate_back_when_dirty_shows_discard_dialog() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                initial.eventSink(SnippetEditorEvent.CodeChanged("some changes"))
                val dirtyState = awaitItem()
                assertTrue(dirtyState.isDirty)

                dirtyState.eventSink(SnippetEditorEvent.NavigateBack)
                val dialogState = awaitItem()
                assertTrue(dialogState.showDiscardDialog)

                // Dismissing dialog
                dialogState.eventSink(SnippetEditorEvent.DismissDiscardDialog)
                val dismissedState = awaitItem()
                assertFalse(dismissedState.showDiscardDialog)

                // Navigate back again to show dialog, then confirm discard
                dismissedState.eventSink(SnippetEditorEvent.NavigateBack)
                val dialogStateAgain = awaitItem()
                assertTrue(dialogStateAgain.showDiscardDialog)

                dialogStateAgain.eventSink(SnippetEditorEvent.ConfirmDiscard)
                val confirmedState = awaitItem()
                assertFalse(confirmedState.showDiscardDialog)
                navigator.awaitPop()
            }
        }

    @Test
    fun navigate_back_when_clean_immediately_pops() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                assertFalse(initial.isDirty)

                initial.eventSink(SnippetEditorEvent.NavigateBack)
                navigator.awaitPop()
            }
        }

    @Test
    fun ask_ai_with_code_navigates_to_chat_screen_with_context() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                initial.eventSink(SnippetEditorEvent.TitleChanged("My Snippet"))
                awaitItem()
                initial.eventSink(SnippetEditorEvent.LanguageSelected("kotlin"))
                awaitItem()
                initial.eventSink(SnippetEditorEvent.CodeChanged("fun hello() = Unit"))
                val withCode = awaitItem()

                withCode.eventSink(SnippetEditorEvent.AskAi)
                val next = navigator.awaitNextScreen() as ChatScreen
                assertEquals("fun hello() = Unit", next.initialCode)
                assertEquals("kotlin", next.initialLanguage)
                assertEquals("My Snippet", next.initialTitle)
            }
        }

    @Test
    fun tag_management_adds_and_removes_tags() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()

                initial.eventSink(SnippetEditorEvent.AddTag("compose"))
                val withOne = awaitItem()
                assertEquals(listOf("compose"), withOne.tags)

                withOne.eventSink(SnippetEditorEvent.AddTag("kotlin"))
                val withTwo = awaitItem()
                assertEquals(listOf("compose", "kotlin"), withTwo.tags)

                withTwo.eventSink(SnippetEditorEvent.RemoveTag("compose"))
                val afterRemove = awaitItem()
                assertEquals(listOf("kotlin"), afterRemove.tags)
            }
        }

    @Test
    fun tag_addition_strips_leading_hashes() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()

                initial.eventSink(SnippetEditorEvent.AddTag("##android"))
                val withOne = awaitItem()
                assertEquals(listOf("android"), withOne.tags)

                withOne.eventSink(SnippetEditorEvent.AddTag("#compose"))
                val withTwo = awaitItem()
                assertEquals(listOf("android", "compose"), withTwo.tags)
            }
        }

    @Test
    fun tag_addition_splits_by_comma_and_space() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()

                // Split by comma with space
                initial.eventSink(SnippetEditorEvent.AddTag("do, more, polish"))
                val withComma = awaitItem()
                assertEquals(listOf("do", "more", "polish"), withComma.tags)

                // Split by space
                withComma.eventSink(SnippetEditorEvent.AddTag("jetpack compose"))
                val withSpace = awaitItem()
                assertEquals(listOf("do", "more", "polish", "jetpack", "compose"), withSpace.tags)

                // Split with leading hashes and commas
                withSpace.eventSink(SnippetEditorEvent.AddTag("#android, #kotlin"))
                val withHashes = awaitItem()
                assertEquals(listOf("do", "more", "polish", "jetpack", "compose", "android", "kotlin"), withHashes.tags)
            }
        }

    @Test
    fun tag_addition_deduplicates_case_insensitively() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()

                initial.eventSink(SnippetEditorEvent.AddTag("tag1, TAG1, tag2"))
                val withDups = awaitItem()
                assertEquals(listOf("tag1", "tag2"), withDups.tags)

                withDups.eventSink(SnippetEditorEvent.AddTag("Tag2, tag3"))
                val withMoreDups = awaitItem()
                assertEquals(listOf("tag1", "tag2", "tag3"), withMoreDups.tags)
            }
        }

    @Test
    fun editor_opened_on_existing_snippet_normalizes_comma_separated_tags() =
        runTest {
            val snippetWithCommaTag =
                testSnippet.copy(
                    id = 99L,
                    tags = listOf(Tag(name = "do, more, polish"), Tag(name = "go")),
                )
            val navigator = FakeNavigator(SnippetEditorScreen(id = 99L))
            val snippetRepo = FakeSnippetRepository(listOf(snippetWithCommaTag))
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 99L),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // Loading
                val loaded = awaitItem()
                assertEquals(listOf("do", "more", "polish", "go"), loaded.tags)
            }
        }

    @Test
    fun tag_removal_strips_leading_hashes_and_ignores_case() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()

                initial.eventSink(SnippetEditorEvent.AddTag("session"))
                val withOne = awaitItem()
                assertEquals(listOf("session"), withOne.tags)

                withOne.eventSink(SnippetEditorEvent.RemoveTag("#Session"))
                val afterRemove = awaitItem()
                assertEquals(emptyList<String>(), afterRemove.tags)
            }
        }

    @Test
    fun appearance_settings_are_observed_and_passed_to_state() =
        runTest {
            val navigator = FakeNavigator(SnippetEditorScreen())
            val snippetRepo = FakeSnippetRepository()
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(),
                    navigator = navigator,
                    snippetRepository = snippetRepo,
                    settingsRepository = settingsRepository,
                )

            presenterTestOf({ presenter.present() }) {
                val initial = awaitItem()
                assertEquals(AppearanceSettings.Default, initial.appearanceSettings)

                val custom = AppearanceSettings.Default.copy(fontSize = 18, showLineNumbers = false)
                settingsRepository.updateSettings(custom)

                val updatedState = awaitItem()
                assertEquals(18, updatedState.appearanceSettings.fontSize)
                assertFalse(updatedState.appearanceSettings.showLineNumbers)
            }
        }

    @Test
    fun editor_runs_code_and_updates_output_state() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )
            playgroundRepo.executionResult =
                PlaygroundExecutionResult.Success(
                    output = "Hello from Editor",
                    isCached = true,
                    executionTimeMs = 22,
                )
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 42L),
                    snippetRepository = FakeSnippetRepository(listOf(testSnippet)),
                    playgroundRepository = playgroundRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // Loading
                val loaded = awaitItem()
                assertTrue(loaded.isPlaygroundSupported)
                assertFalse(loaded.showOutputSheet)

                loaded.eventSink(SnippetEditorEvent.RunCode(bypassCache = true))

                var state = awaitItem()
                while (state.isExecutingCode || state.executionResult == null) {
                    state = awaitItem()
                }

                assertTrue(state.showOutputSheet)
                assertFalse(state.isExecutingCode)
                assertNotNull(state.executionResult)
                assertTrue(state.executionResult is PlaygroundExecutionResult.Success)
                assertEquals("Hello from Editor", (state.executionResult as PlaygroundExecutionResult.Success).output)

                assertEquals(testSnippet.code, playgroundRepo.lastExecutedCode)
                assertEquals("kotlin", playgroundRepo.lastExecutedLanguage)
                assertTrue(playgroundRepo.lastBypassCache)

                state.eventSink(SnippetEditorEvent.DismissOutputSheet)
                val dismissed = awaitItem()
                assertFalse(dismissed.showOutputSheet)
            }
        }

    @Test
    fun editor_offline_surfaces_snackbar_and_does_not_open_sheet() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )
            playgroundRepo.isOnline = false
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 42L),
                    snippetRepository = FakeSnippetRepository(listOf(testSnippet)),
                    playgroundRepository = playgroundRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // Loading
                val loaded = awaitItem()
                assertFalse(loaded.showOutputSheet)
                assertNull(loaded.snackbarMessage)

                loaded.eventSink(SnippetEditorEvent.RunCode())

                val offlineState = awaitItem()
                assertFalse(offlineState.showOutputSheet)
                assertFalse(offlineState.isExecutingCode)
                assertNotNull(offlineState.snackbarMessage)
                assertTrue(offlineState.snackbarMessage!!.contains("offline"))

                offlineState.eventSink(SnippetEditorEvent.DismissSnackbar)
                val dismissedSnackbarState = awaitItem()
                assertNull(dismissedSnackbarState.snackbarMessage)
            }
        }

    @Test
    fun editor_when_playground_disabled_in_settings_isPlaygroundSupported_is_false() =
        runTest {
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = false, hasAcceptedDisclaimer = false),
                )
            val presenter =
                createPresenter(
                    screen = SnippetEditorScreen(id = 42L),
                    snippetRepository = FakeSnippetRepository(listOf(testSnippet)),
                    playgroundRepository = playgroundRepo,
                )

            presenterTestOf({ presenter.present() }) {
                awaitItem() // Loading
                val loaded = awaitItem()
                assertFalse(loaded.isPlaygroundSupported)
            }
        }
}
