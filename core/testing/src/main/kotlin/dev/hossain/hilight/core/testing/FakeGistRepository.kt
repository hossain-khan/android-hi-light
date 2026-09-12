package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.GistRepository
import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.UpdateGistRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeGistRepository(
    initialAuthState: GitHubAuthState = GitHubAuthState.Unauthenticated,
    initialGists: List<Gist> = emptyList(),
) : GistRepository {
    private val _authState = MutableStateFlow(initialAuthState)
    override val authState: Flow<GitHubAuthState> = _authState.asStateFlow()

    private val _gists = MutableStateFlow(initialGists)
    override val gists: Flow<List<Gist>> = _gists.asStateFlow()

    fun setAuthState(state: GitHubAuthState) {
        _authState.value = state
    }

    fun setGists(gists: List<Gist>) {
        _gists.value = gists
    }

    override fun getGist(gistId: String): Flow<Gist?> = _gists.map { list -> list.find { it.id == gistId } }

    var saveTokenResult: Result<GitHubUser> =
        Result.success(
            GitHubUser(
                login = "testuser",
                name = "Test User",
                avatarUrl = "https://avatars.githubusercontent.com/u/12345",
                publicGists = 10,
                htmlUrl = "https://github.com/testuser",
            ),
        )

    override suspend fun saveToken(token: String): Result<GitHubUser> =
        saveTokenResult.also { result ->
            result.onSuccess { user ->
                _authState.value = GitHubAuthState(isAuthenticated = true, token = token, user = user)
            }
        }

    override suspend fun clearAuth(): Result<Unit> {
        _authState.value = GitHubAuthState.Unauthenticated
        _gists.value = emptyList()
        return Result.success(Unit)
    }

    var refreshGistsResult: Result<Unit> = Result.success(Unit)

    override suspend fun refreshGists(): Result<Unit> = refreshGistsResult

    var fetchGistDetailResult: Result<Gist>? = null

    override suspend fun fetchGistDetail(gistId: String): Result<Gist> =
        fetchGistDetailResult
            ?: _gists.value.find { it.id == gistId }?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Gist $gistId not found"))

    override suspend fun createGist(request: CreateGistRequest): Result<Gist> {
        val newGist =
            Gist(
                id = "gist-${System.currentTimeMillis()}",
                description = request.description,
                isPublic = request.isPublic,
                createdAt = 1700000000000L,
                updatedAt = 1700000000000L,
                htmlUrl = "https://gist.github.com/testuser/new",
                files = emptyList(),
            )
        _gists.value = listOf(newGist) + _gists.value
        return Result.success(newGist)
    }

    override suspend fun updateGist(
        gistId: String,
        request: UpdateGistRequest,
    ): Result<Gist> {
        val existing =
            _gists.value.find { it.id == gistId }
                ?: return Result.failure(NoSuchElementException("Gist $gistId not found"))
        val updated =
            existing.copy(
                description = request.description ?: existing.description,
                updatedAt = 1700000005000L,
            )
        _gists.value = _gists.value.map { if (it.id == gistId) updated else it }
        return Result.success(updated)
    }

    override suspend fun deleteGist(gistId: String): Result<Unit> {
        _gists.value = _gists.value.filterNot { it.id == gistId }
        return Result.success(Unit)
    }

    var importSnippetResult: Result<Snippet> =
        Result.success(
            Snippet(
                id = 42L,
                title = "Imported Snippet",
                code = "println(\"Hello\")",
                language = "kotlin",
                createdAt = 1700000000000L,
                updatedAt = 1700000000000L,
            ),
        )

    override suspend fun importGistFileToSnippet(
        gistId: String,
        filename: String,
    ): Result<Snippet> = importSnippetResult

    var importAllSnippetsResult: Result<List<Snippet>> =
        Result.success(
            listOf(
                Snippet(
                    id = 42L,
                    title = "Imported Snippet",
                    code = "println(\"Hello\")",
                    language = "kotlin",
                    createdAt = 1700000000000L,
                    updatedAt = 1700000000000L,
                ),
            ),
        )

    override suspend fun importAllGistFilesToSnippets(gistId: String): Result<List<Snippet>> = importAllSnippetsResult

    var exportSnippetResult: Result<Gist> =
        Result.success(
            Gist(
                id = "exported-gist-id",
                description = "Exported snippet",
                isPublic = false,
                createdAt = 1700000000000L,
                updatedAt = 1700000000000L,
                htmlUrl = "https://gist.github.com/testuser/exported-gist-id",
                files = emptyList(),
            ),
        )

    override suspend fun exportSnippetToGist(
        snippetId: Long,
        isPublic: Boolean,
    ): Result<Gist> = exportSnippetResult
}
