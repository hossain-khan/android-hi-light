package dev.hossain.hilight.feature.gist.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class GistListUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleGist =
        Gist(
            id = "gist-123",
            description = "My useful script",
            isPublic = true,
            htmlUrl = "https://gist.github.com/123",
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            files =
                listOf(
                    GistFile(
                        filename = "script.py",
                        language = "Python",
                        content = "print('hello')",
                        size = 14L,
                    ),
                ),
        )

    @Test
    fun unauthenticatedState_displaysConnectPromptAndTriggersConnectAccount() {
        val capturedEvents = mutableListOf<GistListEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    GistListUi(
                        state =
                            GistListState(
                                authState = GitHubAuthState.Unauthenticated,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Connect GitHub Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("Setup Personal Access Token").performClick()

        assertThat(capturedEvents).contains(GistListEvent.ConnectAccountClicked)
    }

    @Test
    fun authenticatedWithGists_clickingGistCard_dispatchesGistClickedEvent() {
        val capturedEvents = mutableListOf<GistListEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    GistListUi(
                        state =
                            GistListState(
                                authState = GitHubAuthState(isAuthenticated = true, user = GitHubUser(login = "octocat")),
                                gists = listOf(sampleGist),
                                allCount = 1,
                                publicCount = 1,
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("My useful script").assertIsDisplayed()
        composeTestRule.onNodeWithText("My useful script").performClick()

        assertThat(capturedEvents).contains(GistListEvent.GistClicked("gist-123"))
    }

    @Test
    fun clickingFab_dispatchesCreateGistClickedEvent() {
        val capturedEvents = mutableListOf<GistListEvent>()

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    GistListUi(
                        state =
                            GistListState(
                                authState = GitHubAuthState(isAuthenticated = true, user = GitHubUser(login = "octocat")),
                                gists = listOf(sampleGist),
                                eventSink = { capturedEvents.add(it) },
                            ),
                    )
                }
            }
        }

        composeTestRule.onNodeWithContentDescription("New Gist").performClick()
        assertThat(capturedEvents).contains(GistListEvent.CreateGistClicked)
    }
}
