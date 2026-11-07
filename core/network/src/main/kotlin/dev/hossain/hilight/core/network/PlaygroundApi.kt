package dev.hossain.hilight.core.network

import dev.hossain.hilight.core.network.model.PlaygroundExecuteRequest
import dev.hossain.hilight.core.network.model.PlaygroundExecuteResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit service definition for the Edge Code Playground gateway.
 *
 * Microservice base URL defaults to: https://code-playground.gohk.xyz/
 */
interface PlaygroundApi {
    companion object {
        const val DEFAULT_BASE_URL = "https://code-playground.gohk.xyz/"
    }

    /**
     * Executes the supplied code snippet on the Cloudflare edge worker compiler gateway.
     */
    @POST("api/v1/execute")
    suspend fun execute(
        @Body request: PlaygroundExecuteRequest,
        @Header("Authorization") authorization: String? = null,
        @Header("X-Cache-Bypass") cacheBypass: String? = null,
    ): PlaygroundExecuteResponse
}
