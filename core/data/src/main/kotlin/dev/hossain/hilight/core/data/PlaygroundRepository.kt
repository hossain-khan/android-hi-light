package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for interacting with the Edge Code Playground execution microservice.
 */
interface PlaygroundRepository {
    /**
     * Observable stream of user playground preferences (e.g. opt-in enable state, disclaimer acceptance).
     */
    val playgroundSettings: Flow<PlaygroundSettings>

    /**
     * Updates whether playground code execution is enabled.
     */
    suspend fun setPlaygroundEnabled(enabled: Boolean)

    /**
     * Updates whether the user has reviewed and accepted the remote execution disclaimer.
     */
    suspend fun setDisclaimerAccepted(accepted: Boolean)

    /**
     * Fetches attribution information for all supported playground runners.
     *
     * Falls back to bundled static defaults if offline or if network request fails.
     */
    suspend fun getAttributions(): PlaygroundAttributions

    /**
     * Checks if the given [language] is supported by the Edge Playground runner.
     */
    fun isLanguageSupported(language: String?): Boolean

    /**
     * Returns true if the device currently appears to have internet connectivity.
     */
    fun isNetworkOnline(): Boolean

    /**
     * Executes the provided [code] snippet for the specified [language].
     *
     * @param code The source code text to compile and run.
     * @param language The programming language identifier (e.g. "kotlin", "rust", "go").
     * @param bypassCache When true, forces the edge proxy to bypass cache and execute upstream.
     * @return [PlaygroundExecutionResult] indicating success, compilation error, or network error.
     */
    suspend fun executeCode(
        code: String,
        language: String,
        bypassCache: Boolean = false,
    ): PlaygroundExecutionResult

    /**
     * Saves a custom Bearer authentication token for the playground runner.
     */
    suspend fun setAuthToken(token: String)

    /**
     * Returns the currently configured Bearer authentication token, if any.
     */
    suspend fun getAuthToken(): String?
}
