package dev.hossain.hilight.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.screens.OssLicensesScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(SettingsScreen::class, AppScope::class)
@Composable
fun SettingsPresenter(
    navigator: Navigator,
    settingsRepository: SettingsRepository,
): SettingsState {
    val settings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
    val chatSettings by settingsRepository.chatSettings.collectAsState(initial = ChatSettings.Default)
    val coroutineScope = rememberCoroutineScope()

    return SettingsState(
        settings = settings,
        chatSettings = chatSettings,
        appVersion = "0.1.0",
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

                is SettingsEvent.SetFontSize -> {
                    coroutineScope.launch { settingsRepository.setFontSize(event.fontSize) }
                }

                is SettingsEvent.SetMonospaceFamily -> {
                    coroutineScope.launch { settingsRepository.setMonospaceFamily(event.family) }
                }

                is SettingsEvent.SetShowLineNumbers -> {
                    coroutineScope.launch { settingsRepository.setShowLineNumbers(event.show) }
                }

                is SettingsEvent.SetSoftWrap -> {
                    coroutineScope.launch { settingsRepository.setSoftWrap(event.softWrap) }
                }

                is SettingsEvent.SetChatProvider -> {
                    coroutineScope.launch {
                        settingsRepository.setChatProvider(event.provider)
                        // If model is blank or matches a known default, adapt model to the chosen provider
                        if (chatSettings.customModel.isBlank() ||
                            chatSettings.customModel == ChatSettings.DEFAULT_OPENROUTER_MODEL ||
                            chatSettings.customModel == ChatSettings.DEFAULT_OPENCODE_MODEL
                        ) {
                            val defaultModel =
                                when (event.provider) {
                                    ChatProvider.OPENCODE_BYOK -> ChatSettings.DEFAULT_OPENCODE_MODEL
                                    ChatProvider.OPENROUTER_BYOK -> ChatSettings.DEFAULT_OPENROUTER_MODEL
                                    else -> ""
                                }
                            if (defaultModel.isNotEmpty()) {
                                settingsRepository.setChatCustomModel(defaultModel)
                            }
                        }
                    }
                }

                is SettingsEvent.SetChatApiKey -> {
                    coroutineScope.launch { settingsRepository.setChatApiKey(event.apiKey) }
                }

                is SettingsEvent.SetChatCustomModel -> {
                    coroutineScope.launch { settingsRepository.setChatCustomModel(event.model) }
                }

                is SettingsEvent.SetChatCustomEndpoint -> {
                    coroutineScope.launch { settingsRepository.setChatCustomEndpoint(event.endpoint) }
                }

                SettingsEvent.OpenOssLicenses -> {
                    navigator.goTo(OssLicensesScreen)
                }
            }
        },
    )
}
