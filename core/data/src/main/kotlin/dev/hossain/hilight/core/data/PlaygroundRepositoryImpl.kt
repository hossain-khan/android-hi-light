package dev.hossain.hilight.core.data

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dev.hossain.hilight.core.datastore.CredentialKey
import dev.hossain.hilight.core.datastore.PlaygroundSettingsRepository
import dev.hossain.hilight.core.datastore.SecureCredentialStore
import dev.hossain.hilight.core.model.PlaygroundAttributions
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundLanguage
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.network.PlaygroundApi
import dev.hossain.hilight.core.network.model.PlaygroundExecuteRequest
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class PlaygroundRepositoryImpl(
    private val api: PlaygroundApi,
    private val application: Application,
    private val credentialStore: SecureCredentialStore,
    private val playgroundSettingsRepository: PlaygroundSettingsRepository,
) : PlaygroundRepository {
    internal var networkOnlineChecker: () -> Boolean = { checkSystemNetworkOnline() }

    override val playgroundSettings: Flow<PlaygroundSettings> = playgroundSettingsRepository.settings

    override suspend fun setPlaygroundEnabled(enabled: Boolean) {
        playgroundSettingsRepository.setEnabled(enabled)
    }

    override suspend fun setDisclaimerAccepted(accepted: Boolean) {
        playgroundSettingsRepository.setDisclaimerAccepted(accepted)
    }

    private var cachedAttributions: PlaygroundAttributions? = null

    override suspend fun getAttributions(): PlaygroundAttributions =
        withContext(Dispatchers.IO) {
            cachedAttributions?.let { return@withContext it }
            if (!networkOnlineChecker()) {
                return@withContext PlaygroundAttributions.DEFAULT_ATTRIBUTIONS
            }
            try {
                val response = api.getAttributions()
                val domain = response.toDomain()
                cachedAttributions = domain
                domain
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                PlaygroundAttributions.DEFAULT_ATTRIBUTIONS
            }
        }

    override fun isLanguageSupported(language: String?): Boolean = PlaygroundLanguage.isSupported(language)

    override fun isNetworkOnline(): Boolean = networkOnlineChecker()

    override suspend fun setAuthToken(token: String) {
        if (token.isBlank()) {
            credentialStore.remove(CredentialKey.PLAYGROUND_TOKEN)
        } else {
            credentialStore.write(CredentialKey.PLAYGROUND_TOKEN, token.trim())
        }
    }

    override suspend fun getAuthToken(): String? {
        val stored = credentialStore.read(CredentialKey.PLAYGROUND_TOKEN)
        return if (!stored.isNullOrBlank()) {
            stored
        } else if (BuildConfig.DEFAULT_PLAYGROUND_AUTH_TOKEN.isNotBlank()) {
            BuildConfig.DEFAULT_PLAYGROUND_AUTH_TOKEN
        } else {
            null
        }
    }

    override suspend fun executeCode(
        code: String,
        language: String,
        bypassCache: Boolean,
    ): PlaygroundExecutionResult =
        withContext(Dispatchers.IO) {
            try {
                val targetLang =
                    PlaygroundLanguage.fromLanguage(language)
                        ?: return@withContext PlaygroundExecutionResult.NetworkError("Language '$language' is not supported.")

                val settings = playgroundSettingsRepository.settings.first()
                if (!settings.isEnabled) {
                    return@withContext PlaygroundExecutionResult.NetworkError("Code execution is currently disabled in Settings.")
                }

                if (code.isBlank()) {
                    return@withContext PlaygroundExecutionResult.NetworkError("Code cannot be empty.")
                }

                if (!networkOnlineChecker()) {
                    return@withContext PlaygroundExecutionResult.NetworkError("Internet connection required to run code.")
                }

                val authToken = getAuthToken()
                val authHeader = if (!authToken.isNullOrBlank()) "Bearer $authToken" else null

                val edition = if (targetLang == PlaygroundLanguage.RUST) "2021" else null
                val cacheBypassHeader = if (bypassCache) "true" else null

                val request =
                    PlaygroundExecuteRequest(
                        language = targetLang.identifier,
                        code = code,
                        edition = edition,
                        bypassCache = bypassCache,
                        autoWrapMain = targetLang == PlaygroundLanguage.KOTLIN,
                    )

                val response =
                    api.execute(
                        request = request,
                        authorization = authHeader,
                        cacheBypass = cacheBypassHeader,
                    )

                when (response.status) {
                    "success" -> {
                        val output = response.output.trimEnd().ifEmpty { "Program executed with no output." }
                        PlaygroundExecutionResult.Success(
                            output = output,
                            isCached = response.cached,
                            executionTimeMs = response.executionTimeMs,
                            version = response.version,
                            timestamp = response.timestamp,
                        )
                    }

                    "compilation_error", "runtime_error" -> {
                        val diagnostic = response.error?.trim().orEmpty()
                        PlaygroundExecutionResult.CompilationError(
                            diagnostic = diagnostic.ifEmpty { "Execution failed with status: ${response.status}" },
                            isCached = response.cached,
                            executionTimeMs = response.executionTimeMs,
                        )
                    }

                    "rate_limited" -> {
                        PlaygroundExecutionResult.NetworkError("Rate limit exceeded (60 req/min). Please wait a moment.")
                    }

                    "upstream_timeout" -> {
                        PlaygroundExecutionResult.NetworkError("Execution timed out on the upstream compiler.")
                    }

                    "unauthorized" -> {
                        PlaygroundExecutionResult.NetworkError("Unauthorized: Missing or invalid Bearer token.")
                    }

                    else -> {
                        val message = response.error?.trim().orEmpty()
                        PlaygroundExecutionResult.NetworkError(message.ifEmpty { "Error: ${response.status}" })
                    }
                }
            } catch (_: SocketTimeoutException) {
                PlaygroundExecutionResult.NetworkError("Request timed out. The playground took too long to respond.")
            } catch (e: HttpException) {
                val statusCode = e.response()?.code() ?: 0
                val errorBody =
                    e
                        .response()
                        ?.errorBody()
                        ?.string()
                        ?.trim()
                val message =
                    if (!errorBody.isNullOrEmpty()) {
                        "Playground error ($statusCode): $errorBody"
                    } else {
                        "HTTP $statusCode"
                    }
                PlaygroundExecutionResult.NetworkError(message)
            } catch (_: IOException) {
                PlaygroundExecutionResult.NetworkError("Network error: Unable to reach the playground server.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PlaygroundExecutionResult.NetworkError(e.message ?: "An unexpected error occurred.")
            }
        }

    private fun checkSystemNetworkOnline(): Boolean {
        val cm = application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        return try {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: SecurityException) {
            // ACCESS_NETWORK_STATE is not declared (INTERNET-only policy); fail open and let Retrofit surface errors.
            true
        }
    }
}
