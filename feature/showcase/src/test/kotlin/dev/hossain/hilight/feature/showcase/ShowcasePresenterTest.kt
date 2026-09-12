package dev.hossain.hilight.feature.showcase

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ShowcasePresenterTest {
    @Test
    fun `initial state emits expected defaults`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val state = awaitItem()
                assertThat(state.selectedSection).isEqualTo(ShowcaseSection.THEMES)
                assertThat(state.selectedSample.id).isEqualTo("kotlin")
                assertThat(state.availableThemes).isNotEmpty()
                assertThat(state.availableSamples).isNotEmpty()
                assertThat(state.isStreamingActive).isFalse()
                assertThat(state.streamingSpeedMultiplier).isEqualTo(1.0f)
            }
        }

    @Test
    fun `switching theme updates selected theme and active highlight theme`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.SelectTheme("dracula-dark"))
                val updated = awaitItem()

                assertThat(updated.selectedThemeId).isEqualTo("dracula-dark")
            }
        }

    @Test
    fun `switching sample updates selected sample`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.SelectSample("rust"))
                val updated = awaitItem()

                assertThat(updated.selectedSample.id).isEqualTo("rust")
                assertThat(updated.selectedSample.language).isEqualTo("rust")
            }
        }

    @Test
    fun `switching section updates selectedSection`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.SelectSection(ShowcaseSection.STREAMING))
                val updated = awaitItem()

                assertThat(updated.selectedSection).isEqualTo(ShowcaseSection.STREAMING)
            }
        }

    @Test
    fun `changing streaming speed updates multiplier`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.SetStreamingSpeed(2.0f))
                val updated = awaitItem()

                assertThat(updated.streamingSpeedMultiplier).isEqualTo(2.0f)
            }
        }

    @Test
    fun `recording metrics updates parseDurationMs`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.RecordHighlightMetrics(42L))
                val updated = awaitItem()

                assertThat(updated.parseDurationMs).isEqualTo(42L)
            }
        }

    @Test
    fun `save to notebook saves snippet and shows user message`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                initial.eventSink(ShowcaseEvent.SaveToNotebook(ShowcaseSamples.pythonSample))
                val updated = awaitItem()

                assertThat(updated.userMessage).contains("Saved")
                val savedSnippets = snippetRepo.allSnippets.first()
                assertThat(savedSnippets).hasSize(1)
                assertThat(savedSnippets.first().language).isEqualTo("python")

                updated.eventSink(ShowcaseEvent.DismissMessage)
                val cleared = awaitItem()
                assertThat(cleared.userMessage).isNull()
            }
        }

    @Test
    fun `open in editor navigates to snippet editor with seed code`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()

                val testCode = "val x = 10"
                initial.eventSink(ShowcaseEvent.OpenInEditor(code = testCode, language = "kotlin"))

                val destination = navigator.awaitNextScreen()
                assertThat(destination).isEqualTo(SnippetEditorScreen(seedCode = testCode))
            }
        }

    @Test
    fun `navigate up pops from backstack`() =
        runTest {
            val navigator = FakeNavigator(root = ShowcaseScreen)
            val snippetRepo = FakeSnippetRepository()
            val settingsRepo = FakeSettingsRepository()

            presenterTestOf({ ShowcasePresenter(navigator, snippetRepo, settingsRepo) }) {
                val initial = awaitItem()
                initial.eventSink(ShowcaseEvent.NavigateUp)

                assertThat(navigator.awaitPop()).isNotNull()
            }
        }
}
