package dev.hossain.hilight.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GitHubUserDto(
    @SerialName("login")
    val login: String,
    @SerialName("name")
    val name: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("html_url")
    val htmlUrl: String? = null,
    @SerialName("public_gists")
    val publicGists: Int = 0,
    @SerialName("private_gists")
    val privateGists: Int = 0,
    @SerialName("total_private_gists")
    val totalPrivateGists: Int = 0,
) {
    val effectivePrivateGists: Int
        get() = if (privateGists > 0) privateGists else totalPrivateGists
}

@Serializable
data class GitHubGistOwnerDto(
    @SerialName("login")
    val login: String,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("html_url")
    val htmlUrl: String? = null,
)

@Serializable
data class GitHubGistFileDto(
    @SerialName("filename")
    val filename: String,
    @SerialName("type")
    val type: String? = null,
    @SerialName("language")
    val language: String? = null,
    @SerialName("raw_url")
    val rawUrl: String? = null,
    @SerialName("size")
    val size: Long = 0L,
    @SerialName("truncated")
    val truncated: Boolean = false,
    @SerialName("content")
    val content: String = "",
)

@Serializable
data class GitHubGistDto(
    @SerialName("id")
    val id: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("public")
    val isPublic: Boolean = false,
    @SerialName("html_url")
    val htmlUrl: String = "",
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = "",
    @SerialName("owner")
    val owner: GitHubGistOwnerDto? = null,
    @SerialName("files")
    val files: Map<String, GitHubGistFileDto> = emptyMap(),
)

@Serializable
data class CreateGistFilePayload(
    @SerialName("content")
    val content: String,
)

@Serializable
data class CreateGistRequestDto(
    @SerialName("description")
    val description: String? = null,
    @SerialName("public")
    val isPublic: Boolean = false,
    @SerialName("files")
    val files: Map<String, CreateGistFilePayload>,
)

@Serializable
data class UpdateGistFilePayload(
    @SerialName("content")
    val content: String? = null,
    @SerialName("filename")
    val filename: String? = null,
)

@Serializable
data class UpdateGistRequestDto(
    @SerialName("description")
    val description: String? = null,
    @SerialName("files")
    val files: Map<String, UpdateGistFilePayload?>,
)
