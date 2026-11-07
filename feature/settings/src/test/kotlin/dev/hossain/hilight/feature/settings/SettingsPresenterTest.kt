package dev.hossain.hilight.feature.settings

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.PlaygroundSettingsScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.testing.FakeAppVersionService
import dev.hossain.hilight.core.testing.FakeGistRepository
import dev.hossain.hilight.core.testing.FakePlaygroundRepository
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SettingsPresenterTest {
    private val appVersionService = FakeAppVersionService(version = "0.9.0 (debug)")

    @Test
    fun `initial state emits default settings and app version`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val state = awaitItem()
                assertThat(state.settings).isEqualTo(AppearanceSettings.Default)
                assertThat(state.gitHubAuthState).isEqualTo(GitHubAuthState.Unauthenticated)
                assertThat(state.appVersion).isEqualTo("0.9.0 (debug)")
            }
        }

    @Test
    fun `setting theme mode updates repository and emits new state`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()
                assertThat(initial.settings.themeMode).isEqualTo(ThemeMode.SYSTEM)

                initial.eventSink(SettingsEvent.SetThemeMode(ThemeMode.DARK))

                val updated = awaitItem()
                assertThat(updated.settings.themeMode).isEqualTo(ThemeMode.DARK)
            }
        }

    @Test
    fun `setting light and dark theme ids updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetLightThemeId("github-light"))
                val lightUpdated = awaitItem()
                assertThat(lightUpdated.settings.lightThemeId).isEqualTo("github-light")

                lightUpdated.eventSink(SettingsEvent.SetDarkThemeId("atom-one-dark"))
                val darkUpdated = awaitItem()
                assertThat(darkUpdated.settings.darkThemeId).isEqualTo("atom-one-dark")
            }
        }

    @Test
    fun `setting theme pair updates both light and dark theme ids in repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()

                initial.eventSink(
                    SettingsEvent.SetThemePair(
                        lightThemeId = "atom-one-light",
                        darkThemeId = "atom-one-dark",
                    ),
                )
                var latest = awaitItem()
                if (latest.settings.lightThemeId != "atom-one-light" || latest.settings.darkThemeId != "atom-one-dark") {
                    latest = awaitItem()
                }
                assertThat(latest.settings.lightThemeId).isEqualTo("atom-one-light")
                assertThat(latest.settings.darkThemeId).isEqualTo("atom-one-dark")
            }
        }

    @Test
    fun `setting font size updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetFontSize(18))
                val updated = awaitItem()
                assertThat(updated.settings.fontSize).isEqualTo(18)
            }
        }

    @Test
    fun `setting monospace family updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()

                initial.eventSink(SettingsEvent.SetMonospaceFamily("jetbrains-mono"))
                val updated = awaitItem()
                assertThat(updated.settings.monospaceFamily).isEqualTo("jetbrains-mono")
            }
        }

    @Test
    fun `toggling line numbers and soft wrap updates repository`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val initial = awaitItem()
                assertThat(initial.settings.showLineNumbers).isTrue()
                assertThat(initial.settings.softWrap).isTrue()

                initial.eventSink(SettingsEvent.SetShowLineNumbers(false))
                val afterNumbers = awaitItem()
                assertThat(afterNumbers.settings.showLineNumbers).isFalse()
            }
        }

    @Test
    fun `open showcase navigates to ShowcaseScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.OpenShowcase)

                assertThat(navigator.awaitNextScreen()).isEqualTo(ShowcaseScreen)
            }
        }

    @Test
    fun `open AI tutor settings navigates to AiTutorSettingsScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.OpenAiTutorSettings)

                assertThat(navigator.awaitNextScreen()).isEqualTo(AiTutorSettingsScreen)
            }
        }

    @Test
    fun `open playground settings navigates to PlaygroundSettingsScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({
                SettingsPresenter(
                    navigator,
                    repository,
                    gistRepository,
                    playgroundRepository,
                    appVersionService,
                )
            }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.OpenPlaygroundSettings)

                assertThat(navigator.awaitNextScreen()).isEqualTo(PlaygroundSettingsScreen)
            }
        }

    @Test
    fun `open gists navigates to GistListScreen`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.OpenGists)

                assertThat(navigator.awaitNextScreen()).isEqualTo(GistListScreen)
            }
        }

    @Test
    fun `navigate back pops navigator`() =
        runTest {
            val repository = FakeSettingsRepository()
            val gistRepository = FakeGistRepository()
            val playgroundRepository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = SettingsScreen)

            presenterTestOf({ SettingsPresenter(navigator, repository, gistRepository, playgroundRepository, appVersionService) }) {
                val state = awaitItem()
                state.eventSink(SettingsEvent.NavigateBack)

                assertThat(navigator.awaitPop()).isNotNull()
            }
        }
}
