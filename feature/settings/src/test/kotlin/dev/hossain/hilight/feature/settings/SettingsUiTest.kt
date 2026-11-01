package dev.hossain.hilight.feature.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SettingsUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun hasRole(role: Role): SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    @Test
    fun themePaletteCard_displaysThemesWithRadioButtonRoleAndDispatchesEventOnSelection() {
        val capturedEvents = mutableListOf<SettingsEvent>()
        val defaultThemeSet = HiLightThemeRegistry.themeSets.first()
        val secondThemeSet = HiLightThemeRegistry.themeSets[1]

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SettingsContent(
                        state =
                            SettingsState(
                                settings = AppearanceSettings.Default,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        // Verify the currently active theme card is selected and has RadioButton role
        composeTestRule
            .onNode(hasText(defaultThemeSet.displayName) and hasRole(Role.RadioButton))
            .assertIsSelected()

        // Click on the second theme card
        composeTestRule
            .onNode(hasText(secondThemeSet.displayName) and hasRole(Role.RadioButton))
            .performClick()

        // Assert that SetThemePair event was dispatched with the second theme's IDs
        assertThat(capturedEvents).contains(
            SettingsEvent.SetThemePair(
                lightThemeId = secondThemeSet.lightThemeId,
                darkThemeId = secondThemeSet.darkThemeId,
            ),
        )
    }
}
