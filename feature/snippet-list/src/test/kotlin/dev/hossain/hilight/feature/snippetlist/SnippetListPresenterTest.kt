package dev.hossain.hilight.feature.snippetlist

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistListScreen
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
    fun `initial state shows recents section`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                val initial = awaitItem()
                assertThat(initial.selectedSection).isEqualTo(SnippetSection.RECENTS)

                val state = awaitItem()
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(1L)
                assertThat(state.availableLanguages).containsExactly("kotlin")
                assertThat(state.availableTags).containsExactly("android", "compose")
            }
        }

    @Test
    fun `switching section switches to saved snippets`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // recents populated
                assertThat(state.selectedSection).isEqualTo(SnippetSection.RECENTS)
                assertThat(state.snippets).hasSize(1)

                state.eventSink(SnippetListEvent.SelectSection(SnippetSection.SAVED))

                state = awaitItem()
                assertThat(state.selectedSection).isEqualTo(SnippetSection.SAVED)

                state = awaitItem()
                assertThat(state.snippets).hasSize(1)
                assertThat(state.snippets.first().id).isEqualTo(2L)
                assertThat(state.availableLanguages).containsExactly("python")
                assertThat(state.availableTags).containsExactly("backend")
            }
        }

    @Test
    fun `search filters snippets within current section`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // recents populated
                assertThat(state.snippets).hasSize(1)

                state.eventSink(SnippetListEvent.UpdateSearchQuery("hello"))
                state = awaitItem() // query updated
                assertThat(state.snippets).hasSize(1)

                state.eventSink(SnippetListEvent.UpdateSearchQuery("nonexistent"))
                state = awaitItem() // query updated
                state = awaitItem() // flow filtered
                assertThat(state.snippets).isEmpty()
            }
        }

    @Test
    fun `language filter filters snippets`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                var state = awaitItem() // recents populated
                assertThat(state.snippets).hasSize(1)

                state.eventSink(SnippetListEvent.SelectLanguage("python"))
                state = awaitItem() // language selected
                state = awaitItem() // flow filtered
                assertThat(state.snippets).isEmpty()

                state.eventSink(SnippetListEvent.SelectLanguage(null))
                state = awaitItem() // language cleared
                state = awaitItem() // flow reset
                assertThat(state.snippets).hasSize(1)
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
    fun `toggling save updates repository`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.ToggleSave(snippetId = 1L, isSaved = true))
                // After toggling save, recents updates and emits state with 0 snippets
                awaitItem()
                val savedSnippet = repository.getSnippetSync(1L)
                assertThat(savedSnippet?.isSaved).isTrue()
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
    fun `clicking open gists navigates to gist list screen`() =
        runTest {
            val repository = FakeSnippetRepository(sampleSnippets)
            val navigator = FakeNavigator(root = SnippetListScreen)

            presenterTestOf({ SnippetListPresenter(navigator, repository, settingsRepository) }) {
                awaitItem() // initial
                val state = awaitItem() // populated
                state.eventSink(SnippetListEvent.OpenGistsClicked)
                assertThat(navigator.awaitNextScreen()).isEqualTo(GistListScreen)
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
}
