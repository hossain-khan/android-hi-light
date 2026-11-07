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
}
