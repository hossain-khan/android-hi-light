package dev.hossain.hilight.core.network

import dev.hossain.hilight.core.network.model.CreateGistRequestDto
import dev.hossain.hilight.core.network.model.GitHubGistDto
import dev.hossain.hilight.core.network.model.GitHubUserDto
import dev.hossain.hilight.core.network.model.UpdateGistRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for GitHub Gists REST API.
 *
 * See GitHub REST documentation: https://docs.github.com/en/rest/gists
 */
interface GitHubGistApi {
    @GET("user")
    suspend fun getUserProfile(
        @Header("Authorization") authHeader: String? = null,
    ): GitHubUserDto

    @GET("gists")
    suspend fun listGists(
        @Header("Authorization") authHeader: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100,
    ): List<GitHubGistDto>

    @GET("gists/{gist_id}")
    suspend fun getGist(
        @Path("gist_id") gistId: String,
        @Header("Authorization") authHeader: String? = null,
    ): GitHubGistDto

    @POST("gists")
    suspend fun createGist(
        @Body request: CreateGistRequestDto,
        @Header("Authorization") authHeader: String? = null,
    ): GitHubGistDto

    @PATCH("gists/{gist_id}")
    suspend fun updateGist(
        @Path("gist_id") gistId: String,
        @Body request: UpdateGistRequestDto,
        @Header("Authorization") authHeader: String? = null,
    ): GitHubGistDto

    @DELETE("gists/{gist_id}")
    suspend fun deleteGist(
        @Path("gist_id") gistId: String,
        @Header("Authorization") authHeader: String? = null,
    )
}
