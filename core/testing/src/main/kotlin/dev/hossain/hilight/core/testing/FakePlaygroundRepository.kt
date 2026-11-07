package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.PlaygroundRepository
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundLanguage

/**
 * Fake implementation of [PlaygroundRepository] for unit and presentation testing.
 */
class FakePlaygroundRepository : PlaygroundRepository {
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

    override fun isLanguageSupported(language: String?): Boolean = PlaygroundLanguage.isSupported(language)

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
