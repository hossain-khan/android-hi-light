package dev.hossain.hilight.core.data

import android.app.Application
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.CredentialKey
import dev.hossain.hilight.core.datastore.PlaygroundSettingsRepository
import dev.hossain.hilight.core.datastore.SecureCredentialStore
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.network.PlaygroundApi
import dev.hossain.hilight.core.network.model.LanguageAttributionDto
import dev.hossain.hilight.core.network.model.PlaygroundAttributionsResponse
import dev.hossain.hilight.core.network.model.PlaygroundExecuteRequest
import dev.hossain.hilight.core.network.model.PlaygroundExecuteResponse
import dev.hossain.hilight.core.network.model.PlaygroundServiceInfoDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class PlaygroundRepositoryTest {
    private val fakeApi =
        object : PlaygroundApi {
            var responseToReturn =
                PlaygroundExecuteResponse(
                    status = "success",
                    language = "kotlin",
                    version = "2.4.0",
                    output = "Result: 42\n",
                    cached = true,
                    executionTimeMs = 18,
                    timestamp = 123456789L,
                )
            var lastRequest: PlaygroundExecuteRequest? = null
            var lastAuthHeader: String? = null
            var lastCacheBypass: String? = null
            var exceptionToThrow: Throwable? = null

            var attributionsResponse =
                PlaygroundAttributionsResponse(
                    status = "ok",
                    service = PlaygroundServiceInfoDto("edge-code-playground", "description", "ISC"),
                    attributions =
                        listOf(
                            LanguageAttributionDto(
                                language = "kotlin",
                                name = "Kotlin",
                                aliases = listOf("kt"),
                                upstreamService = "JetBrains Kotlin Playground",
                                upstreamUrl = "https://play.kotlinlang.org/",
                                repositoryUrl = "https://github.com/JetBrains/kotlin-playground",
                                maintainer = "JetBrains",
                                license = "Apache-2.0",
                                attributionNotice = "Kotlin code execution powered by JetBrains Kotlin Playground.",
                            ),
                        ),
                )

            override suspend fun execute(
                request: PlaygroundExecuteRequest,
                authorization: String?,
                cacheBypass: String?,
            ): PlaygroundExecuteResponse {
                exceptionToThrow?.let { throw it }
                lastRequest = request
                lastAuthHeader = authorization
                lastCacheBypass = cacheBypass
                return responseToReturn
            }

            override suspend fun getAttributions(): PlaygroundAttributionsResponse {
                exceptionToThrow?.let { throw it }
                return attributionsResponse
            }
        }

    private val inMemoryCredentials = mutableMapOf<CredentialKey, String>()
    private val fakeCredentialStore =
        object : SecureCredentialStore {
            override suspend fun read(key: CredentialKey): String? = inMemoryCredentials[key]

            override suspend fun write(
                key: CredentialKey,
                value: String,
            ) {
                inMemoryCredentials[key] = value
            }

            override suspend fun remove(key: CredentialKey) {
                inMemoryCredentials.remove(key)
            }
        }

    private val fakeSettingsRepo =
        object : PlaygroundSettingsRepository {
            val state = MutableStateFlow(PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true))
            override val settings: Flow<PlaygroundSettings> = state.asStateFlow()

            override suspend fun setEnabled(enabled: Boolean) {
                state.value = state.value.copy(isEnabled = enabled)
            }

            override suspend fun setDisclaimerAccepted(accepted: Boolean) {
                state.value = state.value.copy(hasAcceptedDisclaimer = accepted)
            }

            val cachedJson = MutableStateFlow<String?>(null)
            override val cachedAttributionsJson: Flow<String?> = cachedJson.asStateFlow()

            override suspend fun setCachedAttributionsJson(json: String) {
                cachedJson.value = json
            }
        }

    private lateinit var repository: PlaygroundRepositoryImpl

    @Before
    fun setup() {
        inMemoryCredentials.clear()
        fakeApi.exceptionToThrow = null
        fakeApi.lastRequest = null
        fakeApi.lastAuthHeader = null
        fakeApi.lastCacheBypass = null
        fakeSettingsRepo.state.value = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true)
        fakeSettingsRepo.cachedJson.value = null

        repository =
            PlaygroundRepositoryImpl(
                api = fakeApi,
                application = Application(),
                credentialStore = fakeCredentialStore,
                playgroundSettingsRepository = fakeSettingsRepo,
            ).apply {
                networkOnlineChecker = { true }
            }
    }

    @Test
    fun isLanguageSupported_delegatesToPlaygroundLanguage() {
        assertThat(repository.isLanguageSupported("kotlin")).isTrue()
        assertThat(repository.isLanguageSupported("rust")).isTrue()
        assertThat(repository.isLanguageSupported("py")).isTrue()
        assertThat(repository.isLanguageSupported("markdown")).isFalse()
    }

    @Test
    fun executeCode_unsupportedLanguage_returnsNetworkError() =
        runTest {
            val result = repository.executeCode("val a = 1", "markdown")
            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("not supported")
        }

    @Test
    fun executeCode_emptyCode_returnsNetworkError() =
        runTest {
            val result = repository.executeCode("   ", "kotlin")
            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Code cannot be empty")
        }

    @Test
    fun executeCode_offlineNetwork_returnsNetworkError() =
        runTest {
            repository.networkOnlineChecker = { false }

            val result = repository.executeCode("println(1)", "kotlin")
            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Internet connection required")
        }

    @Test
    fun executeCode_successResponse_mapsFieldsCorrectly() =
        runTest {
            repository.setAuthToken("test_secret_token")

            val result = repository.executeCode("println(42)", "kt")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.Success::class.java)
            val success = result as PlaygroundExecutionResult.Success
            assertThat(success.output).isEqualTo("Result: 42")
            assertThat(success.isCached).isTrue()
            assertThat(success.executionTimeMs).isEqualTo(18)
            assertThat(success.version).isEqualTo("2.4.0")

            assertThat(fakeApi.lastRequest?.language).isEqualTo("kotlin")
            assertThat(fakeApi.lastRequest?.autoWrapMain).isTrue()
            assertThat(fakeApi.lastAuthHeader).isEqualTo("Bearer test_secret_token")
        }

    @Test
    fun executeCode_rustLanguage_setsRustEdition2021() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "success",
                    output = "Rust output",
                )

            val result = repository.executeCode("fn main() {}", "rs")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.Success::class.java)
            assertThat(fakeApi.lastRequest?.language).isEqualTo("rust")
            assertThat(fakeApi.lastRequest?.edition).isEqualTo("2021")
            assertThat(fakeApi.lastRequest?.autoWrapMain).isFalse()
        }

    @Test
    fun executeCode_compilationError_mapsDiagnostic() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "compilation_error",
                    error = "error: unresolved reference 'foo'",
                    cached = true,
                    executionTimeMs = 35,
                )

            val result = repository.executeCode("foo()", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.CompilationError::class.java)
            val error = result as PlaygroundExecutionResult.CompilationError
            assertThat(error.diagnostic).isEqualTo("error: unresolved reference 'foo'")
            assertThat(error.isCached).isTrue()
            assertThat(error.executionTimeMs).isEqualTo(35)
        }

    @Test
    fun executeCode_socketTimeout_returnsFriendlyErrorMessage() =
        runTest {
            fakeApi.exceptionToThrow = SocketTimeoutException("Read timed out")

            val result = repository.executeCode("while(true){}", "python")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("timed out")
        }

    @Test
    fun executeCode_rateLimited_returnsRateLimitMessage() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "rate_limited",
                )

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Rate limit exceeded")
        }

    @Test
    fun executeCode_upstreamTimeout_returnsTimeoutMessage() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "upstream_timeout",
                )

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Execution timed out on the upstream compiler")
        }

    @Test
    fun executeCode_unauthorized_returnsUnauthorizedMessage() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "unauthorized",
                )

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Unauthorized")
        }

    @Test
    fun executeCode_unknownStatus_returnsCustomErrorMessage() =
        runTest {
            fakeApi.responseToReturn =
                PlaygroundExecuteResponse(
                    status = "gateway_down",
                    error = "Failed to contact backend",
                )

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).isEqualTo("Failed to contact backend")
        }

    @Test
    fun executeCode_ioException_returnsNetworkErrorMessage() =
        runTest {
            fakeApi.exceptionToThrow = IOException("Connection dropped")

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("Unable to reach the playground server")
        }

    @Test
    fun executeCode_httpException_returnsHttpErrorMessage() =
        runTest {
            val errorResponse =
                Response.error<PlaygroundExecuteResponse>(
                    400,
                    "Validation error: Invalid input".toResponseBody(),
                )
            fakeApi.exceptionToThrow = HttpException(errorResponse)

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat(
                (result as PlaygroundExecutionResult.NetworkError).message,
            ).contains("Playground error (400): Validation error: Invalid input")
        }

    @Test
    fun executeCode_cancellationException_isRethrown() =
        runTest {
            fakeApi.exceptionToThrow = CancellationException("Job was cancelled")

            assertThrows(CancellationException::class.java) {
                kotlinx.coroutines.runBlocking {
                    repository.executeCode("println(1)", "kotlin")
                }
            }
        }

    @Test
    fun executeCode_whenDisabledInSettings_returnsDisabledError() =
        runTest {
            fakeSettingsRepo.setEnabled(false)

            val result = repository.executeCode("println(1)", "kotlin")

            assertThat(result).isInstanceOf(PlaygroundExecutionResult.NetworkError::class.java)
            assertThat((result as PlaygroundExecutionResult.NetworkError).message).contains("disabled in Settings")
        }

    @Test
    fun getAttributions_success_returnsDomainAttributions() =
        runTest {
            val attributions = repository.getAttributions()

            assertThat(attributions.service.name).isEqualTo("edge-code-playground")
            assertThat(attributions.attributions).hasSize(1)
            assertThat(attributions.findForLanguage("kotlin")?.upstreamService).isEqualTo("JetBrains Kotlin Playground")
        }

    @Test
    fun getAttributions_whenOffline_returnsDefaultAttributions() =
        runTest {
            repository.networkOnlineChecker = { false }

            val attributions = repository.getAttributions()

            assertThat(attributions.attributions).hasSize(5)
            assertThat(attributions.findForLanguage("rust")?.upstreamService).isEqualTo("Rust Playground")
        }

    @Test
    fun getAttributions_whenDisabled_doesNotCallApiAndReturnsLocalData() =
        runTest {
            fakeSettingsRepo.setEnabled(false)
            fakeApi.exceptionToThrow = RuntimeException("Should not be called when disabled")

            val attributions = repository.getAttributions()

            assertThat(attributions.attributions).hasSize(5)
            assertThat(attributions.findForLanguage("kotlin")).isNotNull()
        }

    @Test
    fun getAttributions_whenEnabledAndOnline_savesToDataStore() =
        runTest {
            fakeSettingsRepo.setEnabled(true)
            repository.networkOnlineChecker = { true }

            val attributions = repository.getAttributions()

            assertThat(attributions.attributions).hasSize(1)
            assertThat(fakeSettingsRepo.cachedJson.value).isNotNull()
            assertThat(fakeSettingsRepo.cachedJson.value).contains("JetBrains Kotlin Playground")
        }

    @Test
    fun dynamicLanguageDiscovery_enablesLanguageSupportAndExecution() =
        runTest {
            fakeSettingsRepo.setEnabled(true)
            repository.networkOnlineChecker = { true }

            // Configure fake API with a newly added language (Ruby) not present in PlaygroundLanguage enum
            fakeApi.attributionsResponse =
                PlaygroundAttributionsResponse(
                    status = "ok",
                    service = PlaygroundServiceInfoDto("edge-code-playground", "description", "ISC"),
                    attributions =
                        listOf(
                            LanguageAttributionDto(
                                language = "ruby",
                                name = "Ruby",
                                aliases = listOf("rb"),
                                upstreamService = "Ruby Playground",
                                upstreamUrl = "https://play.ruby-lang.org/",
                                repositoryUrl = "https://github.com/ruby/ruby",
                                maintainer = "Ruby Community",
                                license = "BSD-2-Clause",
                                attributionNotice = "Ruby code execution powered by Ruby Playground.",
                            ),
                        ),
                )

            // Before fetching attributions, ruby is not yet dynamically discovered
            // Trigger attributions fetch
            val attributions = repository.getAttributions()
            assertThat(attributions.findForLanguage("ruby")).isNotNull()

            // Verify isLanguageSupported resolves the new dynamic language and its alias
            assertThat(repository.isLanguageSupported("ruby")).isTrue()
            assertThat(repository.isLanguageSupported("rb")).isTrue()

            // Verify executeCode succeeds and sends canonical language identifier
            val result = repository.executeCode("puts 'Hello Ruby'", "rb")
            assertThat(result).isInstanceOf(PlaygroundExecutionResult.Success::class.java)
            assertThat(fakeApi.lastRequest?.language).isEqualTo("ruby")
        }
}
