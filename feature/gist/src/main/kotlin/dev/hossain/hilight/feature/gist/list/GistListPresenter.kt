package dev.hossain.hilight.feature.gist.list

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
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.launch

@CircuitInject(GistListScreen::class, AppScope::class)
@Composable
fun GistListPresenter(
    navigator: Navigator,
    gistRepository: GistRepository,
): GistListState {
    val coroutineScope = rememberCoroutineScope()
    val authState by gistRepository.authState.collectAsState(initial = GitHubAuthState.Unauthenticated)
    val allGists by gistRepository.gists.collectAsState(initial = emptyList())

    var filter by rememberSaveable { mutableStateOf(GistFilter.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filteredGists =
        remember(allGists, filter, searchQuery) {
            allGists.filter { gist ->
                val matchesFilter =
                    when (filter) {
                        GistFilter.ALL -> true
                        GistFilter.PUBLIC -> gist.isPublic
                        GistFilter.SECRET -> !gist.isPublic
                    }
                val matchesQuery =
                    if (searchQuery.isBlank()) {
                        true
                    } else {
                        gist.displayTitle.contains(searchQuery, ignoreCase = true) ||
                            gist.files.any { it.filename.contains(searchQuery, ignoreCase = true) } ||
                            gist.files.any { it.language?.contains(searchQuery, ignoreCase = true) == true }
                    }
                matchesFilter && matchesQuery
            }
        }

    val allCount = remember(allGists) { allGists.size }
    val publicCount = remember(allGists) { allGists.count { it.isPublic } }
    val secretCount = remember(allGists) { allGists.count { !it.isPublic } }

    return GistListState(
        authState = authState,
        filter = filter,
        searchQuery = searchQuery,
        gists = filteredGists,
        allCount = allCount,
        publicCount = publicCount,
        secretCount = secretCount,
        isRefreshing = isRefreshing,
        errorMessage = errorMessage,
    ) { event ->
        when (event) {
            is GistListEvent.SelectFilter -> {
                filter = event.filter
            }

            is GistListEvent.UpdateSearchQuery -> {
                searchQuery = event.query
            }

            is GistListEvent.GistClicked -> {
                navigator.goTo(GistDetailScreen(event.gistId))
            }

            is GistListEvent.CreateGistClicked -> {
                navigator.goTo(GistEditorScreen())
            }

            is GistListEvent.ConnectAccountClicked -> {
                navigator.goTo(GitHubAuthScreen)
            }

            is GistListEvent.RefreshTriggered -> {
                if (!authState.isAuthenticated) return@GistListState
                isRefreshing = true
                coroutineScope.launch {
                    val result = gistRepository.refreshGists()
                    isRefreshing = false
                    result.onFailure { error ->
                        errorMessage = error.localizedMessage ?: "Failed to refresh gists"
                    }
                }
            }

            is GistListEvent.NavigateBack -> {
                navigator.pop()
            }

            is GistListEvent.DismissError -> {
                errorMessage = null
            }
        }
    }
}
