package dev.hossain.hilight.feature.gist.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(GitHubAuthScreen::class, AppScope::class)
@Composable
fun GitHubAuthPresenter(
    navigator: Navigator,
    gistRepository: GistRepository,
): GitHubAuthUiState {
    val authState by gistRepository.authState.collectAsState(initial = GitHubAuthState.Unauthenticated)
    val gists by gistRepository.gists.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    val resolvedAuthState =
        remember(authState, gists) {
            val currentAuthState = authState
            val user = currentAuthState.user
            if (currentAuthState.isAuthenticated && user != null && gists.isNotEmpty()) {
                val resolvedPublic = maxOf(user.publicGists, gists.count { it.isPublic })
                val resolvedPrivate = maxOf(user.totalPrivateGists, gists.count { !it.isPublic })
                if (resolvedPublic != user.publicGists || resolvedPrivate != user.totalPrivateGists) {
                    currentAuthState.copy(
                        user =
                            user.copy(
                                publicGists = resolvedPublic,
                                totalPrivateGists = resolvedPrivate,
                            ),
                    )
                } else {
                    currentAuthState
                }
            } else {
                currentAuthState
            }
        }

    var tokenInput by rememberSaveable { mutableStateOf("") }
    var isTokenVisible by rememberSaveable { mutableStateOf(false) }
    var isValidating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    return GitHubAuthUiState(
        authState = resolvedAuthState,
        tokenInput = tokenInput,
        isTokenVisible = isTokenVisible,
        isValidating = isValidating,
        errorMessage = errorMessage,
        successMessage = successMessage,
    ) { event ->
        when (event) {
            is GitHubAuthEvent.TokenChanged -> {
                tokenInput = event.token
                errorMessage = null
            }

            is GitHubAuthEvent.ToggleTokenVisibility -> {
                isTokenVisible = !isTokenVisible
            }

            is GitHubAuthEvent.ValidateAndSave -> {
                if (tokenInput.isBlank()) {
                    errorMessage = "Please enter a GitHub Personal Access Token"
                    return@GitHubAuthUiState
                }

                isValidating = true
                errorMessage = null
                successMessage = null

                coroutineScope.launch {
                    val result = gistRepository.saveToken(tokenInput)
                    isValidating = false
                    result.fold(
                        onSuccess = { user ->
                            successMessage = "Connected as @${user.login}!"
                            tokenInput = ""
                        },
                        onFailure = { error ->
                            errorMessage =
                                error.localizedMessage
                                    ?: "Failed to validate GitHub token. Check permissions and try again."
                        },
                    )
                }
            }

            is GitHubAuthEvent.Disconnect -> {
                coroutineScope.launch {
                    gistRepository.clearAuth()
                    successMessage = "Disconnected from GitHub"
                }
            }

            is GitHubAuthEvent.NavigateBack -> {
                navigator.pop()
            }

            is GitHubAuthEvent.DismissMessage -> {
                errorMessage = null
                successMessage = null
            }
        }
    }
}
