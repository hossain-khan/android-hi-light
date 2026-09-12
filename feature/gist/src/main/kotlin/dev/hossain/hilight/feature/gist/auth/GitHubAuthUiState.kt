package dev.hossain.hilight.feature.gist.auth

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.GitHubAuthState

@Immutable
data class GitHubAuthUiState(
    val authState: GitHubAuthState = GitHubAuthState.Unauthenticated,
    val tokenInput: String = "",
    val isTokenVisible: Boolean = false,
    val isValidating: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val eventSink: (GitHubAuthEvent) -> Unit = {},
) : CircuitUiState

sealed interface GitHubAuthEvent : CircuitUiEvent {
    data class TokenChanged(
        val token: String,
    ) : GitHubAuthEvent

    data object ToggleTokenVisibility : GitHubAuthEvent

    data object ValidateAndSave : GitHubAuthEvent

    data object Disconnect : GitHubAuthEvent

    data object NavigateBack : GitHubAuthEvent

    data object DismissMessage : GitHubAuthEvent
}
