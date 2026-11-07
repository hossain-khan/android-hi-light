package dev.hossain.hilight.core.network

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.network.model.PlaygroundExecuteRequest
import dev.hossain.hilight.core.network.model.PlaygroundExecuteResponse
import kotlinx.serialization.encodeToString
import org.junit.Test

class PlaygroundDtoTest {
    private val json = NetworkBindings.provideJson()

    @Test
    fun `serialize PlaygroundExecuteRequest omits null edition`() {
        val request =
            PlaygroundExecuteRequest(
                language = "kotlin",
                code = "println(\"hello\")",
                edition = null,
            )

        val serialized = json.encodeToString(request)

        assertThat(serialized).doesNotContain("\"edition\":null")
        assertThat(serialized).doesNotContain("\"edition\"")
        assertThat(serialized).contains("\"language\":\"kotlin\"")
    }

    @Test
    fun `serialize PlaygroundExecuteRequest includes edition when specified`() {
        val request =
            PlaygroundExecuteRequest(
                language = "rust",
                code = "println!(\"hello\");",
                edition = "2021",
            )

        val serialized = json.encodeToString(request)

        assertThat(serialized).contains("\"edition\":\"2021\"")
    }

    @Test
    fun `deserialize PlaygroundExecuteResponse success`() {
        val rawJson =
            """
            {
                "status": "success",
                "language": "kotlin",
                "version": "2.4.0",
                "output": "hello\n",
                "error": null,
                "cached": false,
                "executionTimeMs": 1193,
                "timestamp": 1794011226
            }
            """.trimIndent()

        val response = json.decodeFromString<PlaygroundExecuteResponse>(rawJson)

        assertThat(response.status).isEqualTo("success")
        assertThat(response.language).isEqualTo("kotlin")
        assertThat(response.output).isEqualTo("hello\n")
        assertThat(response.cached).isFalse()
        assertThat(response.executionTimeMs).isEqualTo(1193L)
    }
}
