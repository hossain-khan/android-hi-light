package dev.hossain.hilight.feature.snippetlist

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetListViewMode
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SnippetListPresenterTest {
    private val settingsRepository = FakeSettingsRepository()
    private val sampleSnippets =
        listOf(
            Snippet(
                id = 1L,
                title = "Kotlin Sample",
                code = "fun hello() = println(\"hi\")",
                language = "kotlin",
                tags = listOf(Tag(name = "android"), Tag(name = "compose")),
                isSaved = false,
                createdAt = 100L,
                updatedAt = 100L,
                lastViewedAt = 100L,
            ),
            Snippet(
                id = 2L,
                title = "Python Sample",
                code = "def hello(): print('hi')",
                language = "python",
                tags = listOf(Tag(name = "backend")),
                isSaved = true,
                createdAt = 200L,
                updatedAt = 200L,
                lastViewedAt = 200L,
            ),
        )

    @Test
    fun `initial state shows all snippets`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial

                val state = awaitItem()
                assertThat(state.snippets).hasSize(2)
                assertThat(state.hasSnippets).isTrue()
                assertThat(state.availableLanguages).containsExactly("kotlin", "python")
                assertThat(state.availableTags).containsExactly("android", "compose", "backend")
            }
        }

    @Test
    fun `empty repository sets hasSnippets to false`() =
        runTest {
            val repository = FakeSnippetRepository(emptyList())
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                val state = awaitItem()
                assertThat(state.snippets).isEmpty()
                assertThat(state.hasSnippets).isFalse()
            }
        }

    @Test
    fun `search filters snippets across feed`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // all snippets populated
                assertThat(state.snippets).hasSize(2)

                state.eventSink(SnippetListEvent.UpdateSearchQuery("Kotlin"))
                state = awaitItem() // query updated
                state = awaitItem() // flow filtered
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(1L)

                state.eventSink(SnippetListEvent.UpdateSearchQuery("nonexistent"))
                state = awaitItem() // query updated
                state = awaitItem() // flow filtered
                assertThat(state.snippets).isEmpty()
                assertThat(state.hasSnippets).isTrue()
            }
        }

    @Test
    fun `language filter filters snippets`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // all snippets populated
                assertThat(state.snippets).hasSize(2)

                state.eventSink(SnippetListEvent.SelectLanguage("python"))
                state = awaitItem() // language selected
                state = awaitItem() // flow filtered
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(2L)

                state.eventSink(SnippetListEvent.SelectLanguage(null))
                state = awaitItem() // language cleared
                state = awaitItem() // flow reset
                assertThat(state.snippets).hasSize(2)
            }
        }

    @Test
    fun `clicking snippet navigates to detail screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.SnippetClicked(1L))
                assertThat(navigator.awaitNextScreen()).isEqualTo(SnippetDetailScreen(1L))
            }
        }

    @Test
    fun `clicking create snippet navigates to editor screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.CreateSnippetClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(SnippetEditorScreen())
            }
        }

    @Test
    fun `save filter filters snippets between all, saved, and recents`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // populated
                assertThat(state.snippets).hasSize(2)
                assertThat(state.selectedFilter).isEqualTo(SnippetFilter.ALL)

                // Filter to Saved
                state.eventSink(SnippetListEvent.SelectFilter(SnippetFilter.SAVED))
                state = awaitItem() // filter selected
                state = awaitItem() // flow filtered
                assertThat(state.selectedFilter).isEqualTo(SnippetFilter.SAVED)
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(2L)
                assertThat(state.snippets.first().isSaved).isTrue()

                // Filter to Recents
                state.eventSink(SnippetListEvent.SelectFilter(SnippetFilter.RECENTS))
                state = awaitItem() // filter selected
                state = awaitItem() // flow filtered
                assertThat(state.selectedFilter).isEqualTo(SnippetFilter.RECENTS)
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(1L)
                assertThat(state.snippets.first().isSaved).isFalse()

                // Reset to ALL
                state.eventSink(SnippetListEvent.SelectFilter(SnippetFilter.ALL))
                state = awaitItem() // filter selected
                state = awaitItem() // flow filtered
                assertThat(state.selectedFilter).isEqualTo(SnippetFilter.ALL)
                assertThat(state.snippets).hasSize(2)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `clicking recent badge emits explanation snackbar`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.RecentBadgeClicked)
                var updatedState = awaitItem()
                while (updatedState.snackbarMessage == null) {
                    updatedState = awaitItem()
                }
                assertThat(updatedState.snackbarMessage)
                    .isEqualTo("Recents automatically keep your 50 most recent items. Tap bookmark to keep forever.")
                assertThat(updatedState.snackbarActionLabel).isNull()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `tag filter filters snippets`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // all snippets populated
                assertThat(state.snippets).hasSize(2)

                state.eventSink(SnippetListEvent.SelectTag("compose"))
                state = awaitItem() // tag selected
                state = awaitItem() // flow filtered
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(1L)

                state.eventSink(SnippetListEvent.SelectTag(null))
                state = awaitItem() // tag cleared
                state = awaitItem() // flow reset
                assertThat(state.snippets).hasSize(2)
            }
        }

    @Test
    fun `toggling save updates repository`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.ToggleSave(snippetId = 1L, isSaved = true))
                var updatedState = awaitItem()
                while (updatedState.snackbarMessage == null || !updatedState.snippets.first { it.id == 1L }.isSaved) {
                    updatedState = awaitItem()
                }
                assertThat(updatedState.snippets.first { it.id == 1L }.isSaved).isTrue()
                assertThat(updatedState.snackbarMessage).isEqualTo("Snippet saved to notebook")
                assertThat(updatedState.snackbarActionLabel).isNull()
                val savedSnippet = repository.getSnippetSync(1L)
                assertThat(savedSnippet?.isSaved).isTrue()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `toggling save to unsaved shows recents snackbar with undo and allows restoring`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                // Snippet 2 is saved by default in sampleSnippets
                state.eventSink(SnippetListEvent.ToggleSave(snippetId = 2L, isSaved = false))
                var updatedState = awaitItem()
                while (updatedState.snackbarActionLabel == null || updatedState.snippets.first { it.id == 2L }.isSaved) {
                    updatedState = awaitItem()
                }
                assertThat(updatedState.snippets.first { it.id == 2L }.isSaved).isFalse()
                assertThat(updatedState.snackbarMessage).isEqualTo("Moved to Recents (auto-clears after 50 items)")
                assertThat(updatedState.snackbarActionLabel).isEqualTo("Undo")

                // Tap Undo
                updatedState.eventSink(SnippetListEvent.UndoAction)
                var restoredState = awaitItem()
                while (restoredState.snackbarMessage != null || !restoredState.snippets.first { it.id == 2L }.isSaved) {
                    restoredState = awaitItem()
                }
                assertThat(restoredState.snippets.first { it.id == 2L }.isSaved).isTrue()
                assertThat(repository.getSnippetSync(2L)?.isSaved).isTrue()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `clicking ask ai assistant navigates to chat screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.AskAiAssistantClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(ChatScreen)
            }
        }

    @Test
    fun `clicking open settings navigates to settings screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.OpenSettingsClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(SettingsScreen)
            }
        }

    @Test
    fun `clicking open showcase navigates to showcase screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.OpenShowcaseClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(ShowcaseScreen)
            }
        }

    @Test
    fun `appearance settings are observed and passed to state`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                assertThat(state.appearanceSettings).isEqualTo(AppearanceSettings.Default)

                val custom = AppearanceSettings.Default.copy(fontSize = 18, showLineNumbers = false)
                settingsRepository.updateSettings(custom)

                val updatedState = awaitItem()
                assertThat(updatedState.appearanceSettings.fontSize).isEqualTo(18)
                assertThat(updatedState.appearanceSettings.showLineNumbers).isFalse()
            }
        }

    @Test
    fun `toggling view mode persists to settings repository`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                assertThat(state.viewMode).isEqualTo(SnippetListViewMode.CARDS)

                state.eventSink(SnippetListEvent.ToggleViewMode)
                val updatedState = awaitItem()
                assertThat(updatedState.viewMode).isEqualTo(SnippetListViewMode.COMPACT)

                updatedState.eventSink(SnippetListEvent.ToggleViewMode)
                val toggledBackState = awaitItem()
                assertThat(toggledBackState.viewMode).isEqualTo(SnippetListViewMode.CARDS)
            }
        }

    @Test
    fun `deleting snippet removes it from repository and emits snackbar message`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                assertThat(state.snippets).hasSize(2)

                state.eventSink(SnippetListEvent.DeleteSnippet(1L))
                var stateAfterDelete = awaitItem()
                while (stateAfterDelete.snippets.size != 1 || stateAfterDelete.snackbarMessage == null) {
                    stateAfterDelete = awaitItem()
                }
                assertThat(stateAfterDelete.snackbarMessage).isEqualTo("Snippet deleted")
                assertThat(stateAfterDelete.snippets.first().id).isEqualTo(2L)
                assertThat(repository.getSnippetSync(1L)).isNull()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `undoing delete restores snippet into repository`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated

                state.eventSink(SnippetListEvent.DeleteSnippet(1L))
                var stateAfterDelete = awaitItem()
                while (stateAfterDelete.snippets.size != 1 || stateAfterDelete.snackbarMessage == null) {
                    stateAfterDelete = awaitItem()
                }
                assertThat(stateAfterDelete.snippets).hasSize(1)
                assertThat(stateAfterDelete.snackbarMessage).isEqualTo("Snippet deleted")

                stateAfterDelete.eventSink(SnippetListEvent.UndoDelete)
                var stateAfterUndo = awaitItem()
                while (stateAfterUndo.snippets.size != 2 || stateAfterUndo.snackbarMessage != null) {
                    stateAfterUndo = awaitItem()
                }
                assertThat(stateAfterUndo.snippets).hasSize(2)
                assertThat(stateAfterUndo.snackbarMessage as Any?).isNull()
                assertThat(repository.getSnippetSync(1L)).isNotNull()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `dismissing snackbar clears snackbar message`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated

                state.eventSink(SnippetListEvent.DeleteSnippet(1L))
                var stateAfterDelete = awaitItem()
                while (stateAfterDelete.snackbarMessage == null) {
                    stateAfterDelete = awaitItem()
                }
                assertThat(stateAfterDelete.snackbarMessage).isEqualTo("Snippet deleted")

                stateAfterDelete.eventSink(SnippetListEvent.DismissSnackbar)
                var stateAfterDismiss = awaitItem()
                while (stateAfterDismiss.snackbarMessage != null) {
                    stateAfterDismiss = awaitItem()
                }
                assertThat(stateAfterDismiss.snackbarMessage as Any?).isNull()
                cancelAndIgnoreRemainingEvents()
            }
        }
}
