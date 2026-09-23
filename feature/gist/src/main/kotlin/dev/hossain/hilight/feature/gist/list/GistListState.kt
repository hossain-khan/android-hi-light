package dev.hossain.hilight.feature.gist.list

import androidx.compose.runtime.Immutable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GitHubAuthState

enum class GistFilter {
    ALL,
    PUBLIC,
    SECRET,
}

@Immutable
data class GistListState(
    val authState: GitHubAuthState = GitHubAuthState.Unauthenticated,
    val filter: GistFilter = GistFilter.ALL,
    val searchQuery: String = "",
    val gists: List<Gist> = emptyList(),
    val allCount: Int = 0,
    val publicCount: Int = 0,
    val secretCount: Int = 0,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val eventSink: (GistListEvent) -> Unit = {},
) : CircuitUiState

sealed interface GistListEvent : CircuitUiEvent {
    data class SelectFilter(
        val filter: GistFilter,
    ) : GistListEvent

    data class UpdateSearchQuery(
        val query: String,
    ) : GistListEvent

    data class GistClicked(
        val gistId: String,
    ) : GistListEvent

    data object CreateGistClicked : GistListEvent

    data object ConnectAccountClicked : GistListEvent

    data object RefreshTriggered : GistListEvent

    data object NavigateBack : GistListEvent

    data object DismissError : GistListEvent
}
