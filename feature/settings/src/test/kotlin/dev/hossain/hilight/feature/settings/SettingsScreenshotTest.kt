package dev.hossain.hilight.feature.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.ProviderAccountInfo
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.feature.settings.aitutor.AiTutorSettingsState
import dev.hossain.hilight.feature.settings.aitutor.AiTutorSettingsUi
import dev.hossain.hilight.feature.settings.licenses.OSS_LICENSES_DATA
import dev.hossain.hilight.feature.settings.licenses.OssLicensesState
import dev.hossain.hilight.feature.settings.licenses.OssLicensesUi
import dev.hossain.hilight.feature.settings.playground.PlaygroundSettingsState
import dev.hossain.hilight.feature.settings.playground.PlaygroundSettingsUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SettingsScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleHighlight =
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("fun ")
            }
            withStyle(SpanStyle(color = Color(0xFF61AFEF))) {
                append("fibonacci")
            }
            append("(n: Int): Long {\n    ")
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("if ")
            }
            append("(n <= 1) ")
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("return ")
            }
            append("n.toLong()\n    ")
            withStyle(SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold)) {
                append("return ")
            }
            append("fibonacci(n - 1) + fibonacci(n - 2)\n}")
        }

    @Test
    fun settings_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SettingsContent(
                        state =
                            SettingsState(
                                settings = AppearanceSettings.Default,
                                appVersion = "0.9.0 (debug)",
                                eventSink = {},
                            ),
                        prebuiltHighlightSeam = sampleHighlight,
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/settings_light.png")
    }

    @Test
    fun settings_dark() {
        val darkSettings =
            AppearanceSettings.Default.copy(
                themeMode = ThemeMode.DARK,
                fontSize = 16,
            )
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = darkSettings, darkTheme = true) {
                    SettingsContent(
                        state =
                            SettingsState(
                                settings = darkSettings,
                                appVersion = "0.9.0 (debug)",
                                eventSink = {},
                            ),
                        prebuiltHighlightSeam = sampleHighlight,
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/settings_dark.png")
    }

    @Test
    fun settings_byok_openrouter() {
        val byokChatSettings =
            ChatSettings(
                provider = ChatProvider.OPENROUTER_BYOK,
                apiKey = "sk-or-v1-sample-api-key-12345",
                customModel = ChatSettings.DEFAULT_OPENROUTER_MODEL,
            )
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    SettingsContent(
                        state =
                            SettingsState(
                                settings = AppearanceSettings.Default,
                                chatSettings = byokChatSettings,
                                appVersion = "0.9.0 (debug)",
                                eventSink = {},
                            ),
                        prebuiltHighlightSeam = sampleHighlight,
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/settings_byok_openrouter.png")
    }

    @Test
    fun oss_licenses_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                OssLicensesUi(
                    state =
                        OssLicensesState(
                            licenses = OSS_LICENSES_DATA,
                            eventSink = {},
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/oss_licenses_light.png")
    }

    @Test
    fun oss_licenses_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                OssLicensesUi(
                    state =
                        OssLicensesState(
                            licenses = OSS_LICENSES_DATA,
                            eventSink = {},
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/oss_licenses_dark.png")
    }

    @Test
    fun ai_tutor_settings_cloudflare_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                AiTutorSettingsUi(
                    state =
                        AiTutorSettingsState(
                            chatSettings = ChatSettings.Default,
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/ai_tutor_settings_cloudflare_light.png")
    }

    @Test
    fun ai_tutor_settings_byok_openrouter_dark() {
        val byokChatSettings =
            ChatSettings(
                provider = ChatProvider.OPENROUTER_BYOK,
                apiKey = "sk-or-v1-sample-api-key-12345",
                customModel = "anthropic/claude-fable-5",
            )
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                AiTutorSettingsUi(
                    state =
                        AiTutorSettingsState(
                            chatSettings = byokChatSettings,
                            accountInfo =
                                ProviderAccountInfo(
                                    isValid = true,
                                    label = "Personal Account",
                                    creditRemaining = 12.50,
                                    isFreeTier = false,
                                ),
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/ai_tutor_settings_byok_openrouter_dark.png")
    }

    @Test
    fun playground_settings_light() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                PlaygroundSettingsUi(
                    state =
                        PlaygroundSettingsState(
                            playgroundSettings = PlaygroundSettings(isEnabled = false, hasAcceptedDisclaimer = false),
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/playground_settings_light.png")
    }

    @Test
    fun playground_settings_dark() {
        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                PlaygroundSettingsUi(
                    state =
                        PlaygroundSettingsState(
                            playgroundSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                        ),
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/playground_settings_dark.png")
    }
}
