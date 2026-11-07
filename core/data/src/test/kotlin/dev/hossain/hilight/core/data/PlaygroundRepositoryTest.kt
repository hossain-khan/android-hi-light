package dev.hossain.hilight.core.data

import android.app.Application
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.datastore.CredentialKey
import dev.hossain.hilight.core.datastore.SecureCredentialStore
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.network.PlaygroundApi
import dev.hossain.hilight.core.network.model.PlaygroundExecuteRequest
import dev.hossain.hilight.core.network.model.PlaygroundExecuteResponse
import kotlinx.coroutines.CancellationException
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

    private lateinit var repository: PlaygroundRepositoryImpl

    @Before
    fun setup() {
        inMemoryCredentials.clear()
        fakeApi.exceptionToThrow = null
        fakeApi.lastRequest = null
        fakeApi.lastAuthHeader = null
        fakeApi.lastCacheBypass = null

        repository =
            PlaygroundRepositoryImpl(
                api = fakeApi,
                application = Application(),
                credentialStore = fakeCredentialStore,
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
}
