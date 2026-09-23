package dev.hossain.hilight.core.datastore

import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import kotlinx.coroutines.flow.Flow

interface GitHubAuthRepository {
    val authState: Flow<GitHubAuthState>

    suspend fun saveAuth(
        token: String,
        user: GitHubUser,
    )

    suspend fun updateGistCounts(
        publicGists: Int,
        totalPrivateGists: Int,
    )

    suspend fun clearAuth()
}
