package dev.hossain.hilight.feature.settings.playground

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.screens.PlaygroundSettingsScreen
import dev.hossain.hilight.core.testing.FakePlaygroundRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PlaygroundSettingsPresenterTest {
    @Test
    fun `initial state emits default settings and loads attributions`() =
        runTest {
            val repository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                val state = awaitItem()
                assertThat(state.playgroundSettings.isEnabled).isFalse()
                assertThat(state.playgroundSettings.hasAcceptedDisclaimer).isFalse()
                assertThat(state.showDisclaimerDialog).isFalse()
                assertThat(state.attributions.attributions).isNotEmpty()
            }
        }

    @Test
    fun `toggling enabled when disclaimer not accepted opens disclaimer dialog`() =
        runTest {
            val repository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                assertThat(initial.showDisclaimerDialog).isFalse()

                initial.eventSink(PlaygroundSettingsEvent.ToggleEnabled(true))

                val updated = awaitItem()
                assertThat(updated.showDisclaimerDialog).isTrue()
                assertThat(updated.playgroundSettings.isEnabled).isFalse()
            }
        }

    @Test
    fun `dismissing disclaimer dialog closes dialog and does not enable playground`() =
        runTest {
            val repository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(PlaygroundSettingsEvent.ToggleEnabled(true))

                val dialogState = awaitItem()
                assertThat(dialogState.showDisclaimerDialog).isTrue()

                dialogState.eventSink(PlaygroundSettingsEvent.DismissDisclaimer)

                val dismissed = awaitItem()
                assertThat(dismissed.showDisclaimerDialog).isFalse()
                assertThat(dismissed.playgroundSettings.isEnabled).isFalse()
            }
        }

    @Test
    fun `confirming disclaimer dialog marks disclaimer accepted and enables playground`() =
        runTest {
            val repository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                val initial = awaitItem()
                initial.eventSink(PlaygroundSettingsEvent.ToggleEnabled(true))

                val dialogState = awaitItem()
                assertThat(dialogState.showDisclaimerDialog).isTrue()

                dialogState.eventSink(PlaygroundSettingsEvent.ConfirmDisclaimer)

                // Dialog closed
                val closedDialogState = awaitItem()
                assertThat(closedDialogState.showDisclaimerDialog).isFalse()

                // Settings updated
                val enabledState = awaitItem()
                assertThat(enabledState.playgroundSettings.isEnabled).isTrue()
                assertThat(enabledState.playgroundSettings.hasAcceptedDisclaimer).isTrue()
            }
        }

    @Test
    fun `toggling enabled when disclaimer already accepted enables playground directly`() =
        runTest {
            val repository =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = false, hasAcceptedDisclaimer = true),
                )
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                var initial = awaitItem()
                if (!initial.playgroundSettings.hasAcceptedDisclaimer) {
                    initial = awaitItem()
                }
                assertThat(initial.playgroundSettings.hasAcceptedDisclaimer).isTrue()

                initial.eventSink(PlaygroundSettingsEvent.ToggleEnabled(true))

                val enabledState = awaitItem()
                assertThat(enabledState.showDisclaimerDialog).isFalse()
                assertThat(enabledState.playgroundSettings.isEnabled).isTrue()
            }
        }

    @Test
    fun `toggling disabled disables playground`() =
        runTest {
            val repository =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                var initial = awaitItem()
                if (!initial.playgroundSettings.isEnabled) {
                    initial = awaitItem()
                }
                assertThat(initial.playgroundSettings.isEnabled).isTrue()

                initial.eventSink(PlaygroundSettingsEvent.ToggleEnabled(false))

                val disabledState = awaitItem()
                assertThat(disabledState.playgroundSettings.isEnabled).isFalse()
            }
        }

    @Test
    fun `navigate back pops navigator`() =
        runTest {
            val repository = FakePlaygroundRepository()
            val navigator = FakeNavigator(root = PlaygroundSettingsScreen)

            presenterTestOf({ PlaygroundSettingsPresenter(navigator, repository) }) {
                val state = awaitItem()
                state.eventSink(PlaygroundSettingsEvent.NavigateBack)

                assertThat(navigator.awaitPop()).isNotNull()
            }
        }
}
