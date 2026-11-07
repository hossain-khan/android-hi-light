package dev.hossain.hilight.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.AppVersionService
import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.PlaygroundSettingsScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(SettingsScreen::class, AppScope::class)
@Composable
fun SettingsPresenter(
    navigator: Navigator,
    settingsRepository: SettingsRepository,
    gistRepository: GistRepository,
    playgroundRepository: PlaygroundRepository,
    appVersionService: AppVersionService,
): SettingsState {
    val settings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
    val chatSettings by settingsRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val playgroundSettings by playgroundRepository.playgroundSettings.collectAsState(initial = PlaygroundSettings.Default)
    val gitHubAuthState by gistRepository.authState.collectAsState(initial = GitHubAuthState.Unauthenticated)
    val coroutineScope = rememberCoroutineScope()

    return SettingsState(
        settings = settings,
        chatSettings = chatSettings,
        playgroundSettings = playgroundSettings,
        gitHubAuthState = gitHubAuthState,
        appVersion = appVersionService.getApplicationVersion(),
        eventSink = { event ->
            when (event) {
                is SettingsEvent.SetThemeMode -> {
                    coroutineScope.launch { settingsRepository.setThemeMode(event.mode) }
                }

                is SettingsEvent.SetLightThemeId -> {
                    coroutineScope.launch { settingsRepository.setLightThemeId(event.themeId) }
                }

                is SettingsEvent.SetDarkThemeId -> {
                    coroutineScope.launch { settingsRepository.setDarkThemeId(event.themeId) }
                }

                is SettingsEvent.SetThemePair -> {
                    coroutineScope.launch {
                        settingsRepository.setLightThemeId(event.lightThemeId)
                        settingsRepository.setDarkThemeId(event.darkThemeId)
                    }
                }

                is SettingsEvent.SetFontSize -> {
                    coroutineScope.launch { settingsRepository.setFontSize(event.fontSize) }
                }

                is SettingsEvent.SetMonospaceFamily -> {
                    coroutineScope.launch { settingsRepository.setMonospaceFamily(event.family) }
                }

                is SettingsEvent.SetShowLineNumbers -> {
                    coroutineScope.launch { settingsRepository.setShowLineNumbers(event.show) }
                }

                SettingsEvent.OpenAiTutorSettings -> {
                    navigator.goTo(AiTutorSettingsScreen)
                }

                SettingsEvent.OpenPlaygroundSettings -> {
                    navigator.goTo(PlaygroundSettingsScreen)
                }

                SettingsEvent.OpenShowcase -> {
                    navigator.goTo(ShowcaseScreen)
                }

                SettingsEvent.OpenGists -> {
                    navigator.goTo(GistListScreen)
                }

                SettingsEvent.NavigateBack -> {
                    navigator.pop()
                }
            }
        },
    )
}
