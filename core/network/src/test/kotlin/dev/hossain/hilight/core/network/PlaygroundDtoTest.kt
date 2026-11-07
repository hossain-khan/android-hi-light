package dev.hossain.hilight.core.network

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.network.model.PlaygroundAttributionsResponse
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

    @Test
    fun `deserialize PlaygroundAttributionsResponse maps to domain correctly`() {
        val rawJson =
            """
            {
              "status": "ok",
              "timestamp": 1794046410,
              "service": {
                "name": "edge-code-playground",
                "description": "Cloudflare Workers playground proxy & execution microservice with global edge caching and pluggable language runners.",
                "license": "ISC"
              },
              "attributions": [
                {
                  "language": "rust",
                  "name": "Rust",
                  "aliases": ["rust", "rs"],
                  "upstreamService": "Rust Playground",
                  "upstreamUrl": "https://play.rust-lang.org/",
                  "repositoryUrl": "https://github.com/rust-lang/rust-playground",
                  "maintainer": "Rust Community",
                  "license": "MIT / Apache-2.0",
                  "attributionNotice": "Rust code execution powered by the Rust Playground (play.rust-lang.org)."
                },
                {
                  "language": "kotlin",
                  "name": "Kotlin",
                  "aliases": ["kotlin", "kt"],
                  "upstreamService": "JetBrains Kotlin Playground",
                  "upstreamUrl": "https://play.kotlinlang.org/",
                  "repositoryUrl": "https://github.com/JetBrains/kotlin-playground",
                  "maintainer": "JetBrains",
                  "license": "Apache-2.0",
                  "attributionNotice": "Kotlin code execution powered by JetBrains Kotlin Playground (play.kotlinlang.org)."
                }
              ]
            }
            """.trimIndent()

        val response = json.decodeFromString<PlaygroundAttributionsResponse>(rawJson)
        val domain = response.toDomain()

        assertThat(domain.service.name).isEqualTo("edge-code-playground")
        assertThat(domain.service.license).isEqualTo("ISC")
        assertThat(domain.attributions).hasSize(2)

        val rust = domain.findForLanguage("rust")
        assertThat(rust).isNotNull()
        assertThat(rust?.upstreamService).isEqualTo("Rust Playground")
        assertThat(rust?.license).isEqualTo("MIT / Apache-2.0")

        val kotlin = domain.findForLanguage("kt")
        assertThat(kotlin).isNotNull()
        assertThat(kotlin?.name).isEqualTo("Kotlin")
        assertThat(kotlin?.maintainer).isEqualTo("JetBrains")
    }
}
