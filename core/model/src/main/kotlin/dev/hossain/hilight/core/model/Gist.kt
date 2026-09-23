package dev.hossain.hilight.core.model

/**
 * Domain model representing a GitHub Gist.
 */
data class Gist(
    val id: String,
    val description: String?,
    val isPublic: Boolean,
    val htmlUrl: String,
    val createdAt: Long,
    val updatedAt: Long,
    val owner: GistOwner? = null,
    val files: List<GistFile> = emptyList(),
    val filesCount: Int = files.size,
) {
    /**
     * Primary display title: the description if not blank, otherwise the first file name, or fallback.
     */
    val displayTitle: String
        get() =
            description?.takeIf { it.isNotBlank() }
                ?: files.firstOrNull()?.filename
                ?: "Untitled Gist"

    /**
     * Primary language across the gist files, if detected or provided.
     */
    val primaryLanguage: String?
        get() = files.firstOrNull { !it.language.isNullOrBlank() }?.language

    /**
     * Total aggregate size of all files in this gist in bytes.
     */
    val totalSize: Long
        get() = files.sumOf { it.size }

    /**
     * Unique non-blank languages present across the gist files.
     */
    val distinctLanguages: List<String>
        get() = files.mapNotNull { it.language?.takeIf { l -> l.isNotBlank() } }.distinct()

    /**
     * Whether this gist has a user-defined description.
     */
    val hasCustomDescription: Boolean
        get() = !description.isNullOrBlank()
}

/**
 * Domain model representing a file within a GitHub Gist.
 */
data class GistFile(
    val filename: String,
    val language: String? = null,
    val rawUrl: String? = null,
    val size: Long = 0L,
    val content: String = "",
    val isTruncated: Boolean = false,
)

/**
 * Domain model representing the owner/author of a GitHub Gist.
 */
data class GistOwner(
    val login: String,
    val avatarUrl: String? = null,
    val htmlUrl: String? = null,
)

/**
 * Authenticated GitHub user details retrieved via `GET /user`.
 */
data class GitHubUser(
    val login: String,
    val name: String? = null,
    val avatarUrl: String? = null,
    val publicGists: Int = 0,
    val totalPrivateGists: Int = 0,
    val htmlUrl: String? = null,
)

/**
 * Authentication state of the user with GitHub.
 */
data class GitHubAuthState(
    val isAuthenticated: Boolean = false,
    val token: String? = null,
    val user: GitHubUser? = null,
) {
    companion object {
        val Unauthenticated = GitHubAuthState(isAuthenticated = false)
    }
}

/**
 * Request payload for creating a new GitHub Gist.
 */
data class CreateGistRequest(
    val description: String?,
    val isPublic: Boolean,
    val files: Map<String, String>,
)

/**
 * Request payload for updating an existing GitHub Gist.
 */
data class UpdateGistRequest(
    val description: String? = null,
    val files: Map<String, GistFileUpdate?> = emptyMap(),
)

/**
 * File update instruction for GitHub Gists.
 * If mapped to null in the request, signals deletion of that file on GitHub.
 */
data class GistFileUpdate(
    val content: String? = null,
    val filename: String? = null,
)
