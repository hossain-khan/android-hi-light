package dev.hossain.hilight.core.network

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.network.model.CreateGistFilePayload
import dev.hossain.hilight.core.network.model.CreateGistRequestDto
import dev.hossain.hilight.core.network.model.GitHubGistDto
import dev.hossain.hilight.core.network.model.GitHubUserDto
import dev.hossain.hilight.core.network.model.UpdateGistFilePayload
import dev.hossain.hilight.core.network.model.UpdateGistRequestDto
import kotlinx.serialization.json.Json
import org.junit.Test

class GitHubGistDtoTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
        }

    @Test
    fun parseUserProfileJson_validPayload_deserializesCorrectly() {
        val payload =
            """
            {
              "login": "octocat",
              "id": 1,
              "avatar_url": "https://github.com/images/error/octocat_happy.gif",
              "html_url": "https://github.com/octocat",
              "name": "Mona Lisa Octocat",
              "public_gists": 12,
              "private_gists": 5
            }
            """.trimIndent()

        val user = json.decodeFromString<GitHubUserDto>(payload)
        assertThat(user.login).isEqualTo("octocat")
        assertThat(user.name).isEqualTo("Mona Lisa Octocat")
        assertThat(user.publicGists).isEqualTo(12)
        assertThat(user.effectivePrivateGists).isEqualTo(5)
        assertThat(user.avatarUrl).isEqualTo("https://github.com/images/error/octocat_happy.gif")
    }

    @Test
    fun parseUserProfileJson_legacyTotalPrivateGists_deserializesCorrectly() {
        val payload =
            """
            {
              "login": "octocat",
              "public_gists": 12,
              "total_private_gists": 7
            }
            """.trimIndent()

        val user = json.decodeFromString<GitHubUserDto>(payload)
        assertThat(user.effectivePrivateGists).isEqualTo(7)
    }

    @Test
    fun parseGistJson_multiFileGist_deserializesFilesAndOwner() {
        val payload =
            """
            {
              "url": "https://api.github.com/gists/gist-123",
              "id": "gist-123",
              "html_url": "https://gist.github.com/gist-123",
              "public": false,
              "created_at": "2026-09-12T10:00:00Z",
              "updated_at": "2026-09-12T10:30:00Z",
              "description": "Multi-file snippet notebook",
              "owner": {
                "login": "octocat",
                "avatar_url": "https://github.com/images/avatar.png"
              },
              "files": {
                "main.kt": {
                  "filename": "main.kt",
                  "type": "text/plain",
                  "language": "Kotlin",
                  "raw_url": "https://gist.githubusercontent.com/raw/main.kt",
                  "size": 1024,
                  "truncated": false,
                  "content": "fun main() = println(\"Hello\")"
                },
                "utils.kt": {
                  "filename": "utils.kt",
                  "type": "text/plain",
                  "language": "Kotlin",
                  "raw_url": "https://gist.githubusercontent.com/raw/utils.kt",
                  "size": 512,
                  "truncated": false,
                  "content": "val answer = 42"
                }
              }
            }
            """.trimIndent()

        val gist = json.decodeFromString<GitHubGistDto>(payload)
        assertThat(gist.id).isEqualTo("gist-123")
        assertThat(gist.isPublic).isFalse()
        assertThat(gist.description).isEqualTo("Multi-file snippet notebook")
        assertThat(gist.owner?.login).isEqualTo("octocat")
        assertThat(gist.files).hasSize(2)

        val mainFile = gist.files["main.kt"]
        assertThat(mainFile).isNotNull()
        assertThat(mainFile?.language).isEqualTo("Kotlin")
        assertThat(mainFile?.content).isEqualTo("fun main() = println(\"Hello\")")
    }

    @Test
    fun serializeCreateGistRequest_validInput_encodesJsonMatchingSchema() {
        val request =
            CreateGistRequestDto(
                description = "My new gist",
                isPublic = true,
                files =
                    mapOf(
                        "Sample.kt" to CreateGistFilePayload("fun sample() {}"),
                    ),
            )

        val encoded = json.encodeToString(request)
        assertThat(encoded).contains("\"description\":\"My new gist\"")
        assertThat(encoded).contains("\"public\":true")
        assertThat(encoded).contains("\"Sample.kt\"")
        assertThat(encoded).contains("\"content\":\"fun sample() {}\"")
    }

    @Test
    fun serializeUpdateGistRequest_fileDeletion_encodesNullForDeletedFiles() {
        val request =
            UpdateGistRequestDto(
                description = "Renamed and pruned",
                files =
                    mapOf(
                        "old_file.txt" to null,
                        "updated.kt" to UpdateGistFilePayload(content = "new code"),
                    ),
            )

        val encoded = json.encodeToString(request)
        assertThat(encoded).contains("\"old_file.txt\":null")
        assertThat(encoded).contains("\"updated.kt\":{\"content\":\"new code\",\"filename\":null}")
    }
}
