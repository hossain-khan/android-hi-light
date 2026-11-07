package dev.hossain.hilight.core.datastore

import dev.hossain.hilight.core.model.PlaygroundSettings
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing user preferences and opt-in state for remote code execution.
 */
interface PlaygroundSettingsRepository {
    /**
     * Observable stream of current [PlaygroundSettings].
     */
    val settings: Flow<PlaygroundSettings>

    /**
     * Updates whether code playground execution is enabled.
     */
    suspend fun setEnabled(enabled: Boolean)

    /**
     * Updates whether the user has reviewed and accepted the remote execution disclaimer.
     */
    suspend fun setDisclaimerAccepted(accepted: Boolean)

    /**
     * Observable stream of the cached upstream attributions and runner metadata JSON string,
     * or `null` if not yet discovered and persisted.
     */
    val cachedAttributionsJson: Flow<String?>

    /**
     * Persists the serialized upstream attributions JSON payload.
     */
    suspend fun setCachedAttributionsJson(json: String)
}
