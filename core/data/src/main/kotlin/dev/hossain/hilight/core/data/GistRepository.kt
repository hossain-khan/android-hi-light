package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.UpdateGistRequest
import kotlinx.coroutines.flow.Flow

interface GistRepository {
    /**
     * Flow of cached gists from Room database ordered by updated timestamp descending.
     */
    val gists: Flow<List<Gist>>

    /**
     * Flow of current GitHub authentication state.
     */
    val authState: Flow<GitHubAuthState>

    /**
     * Validates [token] against GitHub REST API (`GET /user`) and saves it on success.
     */
    suspend fun saveToken(token: String): Result<GitHubUser>

    /**
     * Clears saved token and clears cached gists from Room database.
     */
    suspend fun clearAuth(): Result<Unit>

    /**
     * Refreshes the user's gists from GitHub REST API and updates the local Room cache.
     */
    suspend fun refreshGists(): Result<Unit>

    /**
     * Observes a specific Gist with all file contents by [gistId] from Room.
     */
    fun getGist(gistId: String): Flow<Gist?>

    /**
     * Fetches the latest Gist details from GitHub API (including full file content) and updates Room cache.
     */
    suspend fun fetchGistDetail(gistId: String): Result<Gist>

    /**
     * Creates a new Gist remotely on GitHub and updates local cache.
     */
    suspend fun createGist(request: CreateGistRequest): Result<Gist>

    /**
     * Updates an existing Gist remotely on GitHub and updates local cache.
     */
    suspend fun updateGist(
        gistId: String,
        request: UpdateGistRequest,
    ): Result<Gist>

    /**
     * Deletes a Gist remotely on GitHub and drops it from local cache.
     */
    suspend fun deleteGist(gistId: String): Result<Unit>

    /**
     * Imports a specific file from a Gist into the local notebook as a saved Snippet.
     */
    suspend fun importGistFileToSnippet(
        gistId: String,
        filename: String,
    ): Result<Snippet>

    /**
     * Imports all files from a Gist into the local notebook as saved Snippets.
     */
    suspend fun importAllGistFilesToSnippets(gistId: String): Result<List<Snippet>>

    /**
     * Exports a local Snippet to GitHub as a new Gist.
     */
    suspend fun exportSnippetToGist(
        snippetId: Long,
        isPublic: Boolean,
    ): Result<Gist>
}
