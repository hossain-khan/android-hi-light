package dev.hossain.hilight.feature.gist

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.GistOwner
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.feature.gist.auth.GitHubAuthUi
import dev.hossain.hilight.feature.gist.auth.GitHubAuthUiState
import dev.hossain.hilight.feature.gist.detail.GistDetailState
import dev.hossain.hilight.feature.gist.detail.GistDetailUi
import dev.hossain.hilight.feature.gist.editor.EditableGistFile
import dev.hossain.hilight.feature.gist.editor.GistEditorState
import dev.hossain.hilight.feature.gist.editor.GistEditorUi
import dev.hossain.hilight.feature.gist.list.GistFilter
import dev.hossain.hilight.feature.gist.list.GistListState
import dev.hossain.hilight.feature.gist.list.GistListUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class GistScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleGist1 =
        Gist(
            id = "gist-1",
            description = "Kotlin Coroutines & Flow Guide",
            isPublic = true,
            createdAt = 1700000000000L,
            updatedAt = 1700000000000L,
            htmlUrl = "https://gist.github.com/octocat/gist-1",
            owner = GistOwner(login = "octocat"),
            files =
                listOf(
                    GistFile(
                        filename = "FlowExtensions.kt",
                        language = "Kotlin",
                        size = 1420L,
                        content =
                            """// Reactive state transformations
fun <T> Flow<T>.throttleFirst(windowDuration: Long): Flow<T> = flow {
    var lastEmissionTime = 0L
    collect { value ->
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEmissionTime >= windowDuration) {
            lastEmissionTime = currentTime
            emit(value)
        }
    }
}
""",
                    ),
                    GistFile(
                        filename = "FlowTests.kt",
                        language = "Kotlin",
                        size = 380L,
                        content = "@Test fun verifyThrottling() = runTest { }",
                    ),
                ),
        )

    private val sampleGist2 =
        Gist(
            id = "gist-2",
            description = "Encrypted Local Key Vault",
            isPublic = false,
            createdAt = 1700001000000L,
            updatedAt = 1700001000000L,
            htmlUrl = "https://gist.github.com/octocat/gist-2",
            owner = GistOwner(login = "octocat"),
            files = listOf(GistFile(filename = "vault_keys.json", language = "JSON", size = 512L, content = "{\n  \"env\": \"prod\"\n}")),
        )

    @Test
    fun gist_auth_unconnected_light() {
        val state =
            GitHubAuthUiState(
                authState = GitHubAuthState.Unauthenticated,
                tokenInput = "",
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                GitHubAuthUi(state = state)
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun gist_auth_connected_dark() {
        val state =
            GitHubAuthUiState(
                authState =
                    GitHubAuthState(
                        isAuthenticated = true,
                        token = "ghp_secure_personal_access_token",
                        user =
                            GitHubUser(
                                login = "octocat",
                                name = "The Octocat",
                                publicGists = 14,
                                totalPrivateGists = 6,
                            ),
                    ),
                successMessage = "Connected as @octocat!",
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                GitHubAuthUi(state = state)
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun gist_list_unauthenticated_light() {
        val state =
            GistListState(
                authState = GitHubAuthState.Unauthenticated,
                gists = emptyList(),
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                GistListUi(state = state)
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun gist_list_populated_dark() {
        val state =
            GistListState(
                authState =
                    GitHubAuthState(
                        isAuthenticated = true,
                        token = "token",
                        user = GitHubUser(login = "octocat"),
                    ),
                filter = GistFilter.ALL,
                allCount = 2,
                publicCount = 1,
                secretCount = 1,
                gists = listOf(sampleGist1, sampleGist2),
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                GistListUi(state = state)
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun gist_detail_multifile_light() {
        val state =
            GistDetailState(
                gistId = sampleGist1.id,
                gist = sampleGist1,
                selectedFileIndex = 0,
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = false, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = false) {
                    GistDetailUi(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun gist_editor_create_dark() {
        val state =
            GistEditorState(
                description = "Compose Canvas Particle Effect",
                isPublic = true,
                files =
                    listOf(
                        EditableGistFile(
                            filename = "ParticleSystem.kt",
                            content = """@Composable
fun ParticleExplosion(count: Int = 50) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Render particles
    }
}
""",
                        ),
                        EditableGistFile(filename = "ParticleMath.kt", content = "data class Vector2D(val x: Float, val y: Float)"),
                    ),
                activeFileIndex = 0,
            )

        composeTestRule.setContent {
            HiLightTheme(darkTheme = true, dynamicColor = false) {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default, darkTheme = true) {
                    GistEditorUi(state = state)
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage()
    }
}
