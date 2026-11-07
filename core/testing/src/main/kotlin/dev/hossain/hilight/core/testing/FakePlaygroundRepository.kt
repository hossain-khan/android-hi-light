package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundLanguage
import dev.hossain.hilight.core.model.PlaygroundSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Fake implementation of [PlaygroundRepository] for unit and presentation testing.
 */
class FakePlaygroundRepository(
    initialSettings: PlaygroundSettings = PlaygroundSettings.Default,
) : PlaygroundRepository {
    private val _playgroundSettings = MutableStateFlow(initialSettings)
    override val playgroundSettings: Flow<PlaygroundSettings> = _playgroundSettings.asStateFlow()

    var attributions: PlaygroundAttributions = PlaygroundAttributions.DEFAULT_ATTRIBUTIONS

    override suspend fun setPlaygroundEnabled(enabled: Boolean) {
        _playgroundSettings.value = _playgroundSettings.value.copy(isEnabled = enabled)
    }

    override suspend fun setDisclaimerAccepted(accepted: Boolean) {
        _playgroundSettings.value = _playgroundSettings.value.copy(hasAcceptedDisclaimer = accepted)
    }

    override suspend fun getAttributions(): PlaygroundAttributions = attributions

    var executionResult: PlaygroundExecutionResult =
        PlaygroundExecutionResult.Success(
            output = "Hello, world!",
            isCached = false,
            executionTimeMs = 42,
        )
    var lastExecutedCode: String? = null
    var lastExecutedLanguage: String? = null
    var lastBypassCache: Boolean = false
    var authToken: String? = null
    var isOnline: Boolean = true

    override fun isLanguageSupported(language: String?): Boolean =
        attributions.findForLanguage(language) != null || PlaygroundLanguage.isSupported(language)

    override fun isNetworkOnline(): Boolean = isOnline

    override suspend fun executeCode(
        code: String,
        language: String,
        bypassCache: Boolean,
    ): PlaygroundExecutionResult {
        lastExecutedCode = code
        lastExecutedLanguage = language
        lastBypassCache = bypassCache
        return executionResult
    }

    override suspend fun setAuthToken(token: String) {
        authToken = token.ifBlank { null }
    }

    override suspend fun getAuthToken(): String? = authToken
}
