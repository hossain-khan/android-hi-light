package dev.hossain.hilight.feature.settings.playground

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.screens.PlaygroundSettingsScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(PlaygroundSettingsScreen::class, AppScope::class)
@Composable
fun PlaygroundSettingsPresenter(
    navigator: Navigator,
    playgroundRepository: PlaygroundRepository,
): PlaygroundSettingsState {
    val playgroundSettings by playgroundRepository.playgroundSettings.collectAsState(
        initial = PlaygroundSettings.Default,
    )
    val coroutineScope = rememberCoroutineScope()

    var showDisclaimerDialog by rememberSaveable { mutableStateOf(false) }
    var attributions by remember { mutableStateOf(PlaygroundAttributions.DEFAULT_ATTRIBUTIONS) }
    var isLoadingAttributions by remember { mutableStateOf(false) }

    LaunchedEffect(playgroundSettings.isEnabled) {
        if (playgroundSettings.isEnabled) {
            val fetched = playgroundRepository.getAttributions()
            if (fetched != attributions) {
                attributions = fetched
            }
        }
    }

    return PlaygroundSettingsState(
        playgroundSettings = playgroundSettings,
        attributions = attributions,
        isLoadingAttributions = isLoadingAttributions,
        showDisclaimerDialog = showDisclaimerDialog,
        eventSink = { event ->
            when (event) {
                is PlaygroundSettingsEvent.ToggleEnabled -> {
                    if (event.enabled) {
                        if (!playgroundSettings.hasAcceptedDisclaimer) {
                            showDisclaimerDialog = true
                        } else {
                            coroutineScope.launch {
                                playgroundRepository.setPlaygroundEnabled(true)
                            }
                        }
                    } else {
                        coroutineScope.launch {
                            playgroundRepository.setPlaygroundEnabled(false)
                        }
                    }
                }

                PlaygroundSettingsEvent.ConfirmDisclaimer -> {
                    showDisclaimerDialog = false
                    coroutineScope.launch {
                        playgroundRepository.setDisclaimerAccepted(true)
                        playgroundRepository.setPlaygroundEnabled(true)
                    }
                }

                PlaygroundSettingsEvent.DismissDisclaimer -> {
                    showDisclaimerDialog = false
                }

                PlaygroundSettingsEvent.RetryLoadAttributions -> {
                    coroutineScope.launch {
                        isLoadingAttributions = true
                        attributions = playgroundRepository.getAttributions()
                        isLoadingAttributions = false
                    }
                }

                PlaygroundSettingsEvent.NavigateBack -> {
                    navigator.pop()
                }
            }
        },
    )
}
