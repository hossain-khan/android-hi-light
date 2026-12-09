package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.database.GistDao
import dev.hossain.hilight.core.datastore.GitHubAuthRepository
import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.model.UpdateGistRequest
import dev.hossain.hilight.core.network.GitHubGistApi
import dev.hossain.hilight.core.network.model.CreateGistFilePayload
import dev.hossain.hilight.core.network.model.CreateGistRequestDto
import dev.hossain.hilight.core.network.model.UpdateGistFilePayload
import dev.hossain.hilight.core.network.model.UpdateGistRequestDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class GistRepositoryImpl(
    private val gitHubGistApi: GitHubGistApi,
    private val gistDao: GistDao,
    private val gitHubAuthRepository: GitHubAuthRepository,
    private val snippetRepository: SnippetRepository,
) : GistRepository {
    override val gists: Flow<List<Gist>> =
        gistDao.getGists().map { entities -> entities.map { it.toDomain() } }

    override val authState: Flow<GitHubAuthState> = gitHubAuthRepository.authState

    private suspend fun getAuthHeader(): String? {
        val token = authState.firstOrNull()?.token
        return token?.let { "Bearer $it" }
    }

    override suspend fun saveToken(token: String): Result<GitHubUser> =
        runCatching {
            val authHeader = "Bearer ${token.trim()}"
            val userDto = gitHubGistApi.getUserProfile(authHeader)
            val domainUser =
                GitHubUser(
                    login = userDto.login,
                    name = userDto.name,
                    avatarUrl = userDto.avatarUrl,
                    publicGists = userDto.publicGists,
                    totalPrivateGists = userDto.effectivePrivateGists,
                    htmlUrl = userDto.htmlUrl,
                )
            gitHubAuthRepository.saveAuth(token.trim(), domainUser)
            syncGistsBestEffort()
            val updatedUser = gitHubAuthRepository.authState.firstOrNull()?.user
            updatedUser ?: domainUser
        }

    /**
     * Populates the local gist cache and syncs counts after saving auth; failures are
     * intentionally ignored so token validation still succeeds when the gist list fetch fails.
     */
    private suspend fun syncGistsBestEffort() {
        refreshGists().fold(onSuccess = {}, onFailure = {})
    }

    override suspend fun clearAuth(): Result<Unit> =
        runCatching {
            gitHubAuthRepository.clearAuth()
            gistDao.clearAllGists()
        }

    override suspend fun refreshGists(): Result<Unit> =
        runCatching {
            val header = getAuthHeader() ?: error("User is not authenticated with GitHub")
            val remoteGists = gitHubGistApi.listGists(authHeader = header, perPage = 100)
            val mapped = remoteGists.map { it.toEntities() }
            gistDao.replaceAllGists(mapped)
            val publicCount = remoteGists.count { it.isPublic }
            val secretCount = remoteGists.count { !it.isPublic }
            gitHubAuthRepository.updateGistCounts(publicGists = publicCount, totalPrivateGists = secretCount)
        }

    override fun getGist(gistId: String): Flow<Gist?> = gistDao.getGistById(gistId).map { it?.toDomain() }

    override suspend fun fetchGistDetail(gistId: String): Result<Gist> =
        runCatching {
            val header = getAuthHeader() ?: error("User is not authenticated with GitHub")
            val dto = gitHubGistApi.getGist(gistId = gistId, authHeader = header)
            val (gistEntity, fileEntities) = dto.toEntities()
            gistDao.upsertGistWithFiles(gistEntity, fileEntities)
            gistDao.getGistById(gistId).first()?.toDomain()
                ?: error("Failed to load gist after saving")
        }

    override suspend fun createGist(request: CreateGistRequest): Result<Gist> =
        runCatching {
            val header = getAuthHeader() ?: error("User is not authenticated with GitHub")
            val filesPayload =
                request.files.mapValues { (_, content) -> CreateGistFilePayload(content) }
            val requestDto =
                CreateGistRequestDto(
                    description = request.description,
                    isPublic = request.isPublic,
                    files = filesPayload,
                )
            val created = gitHubGistApi.createGist(requestDto, authHeader = header)
            val (gistEntity, fileEntities) = created.toEntities()
            gistDao.upsertGistWithFiles(gistEntity, fileEntities)
            gistDao.getGistById(created.id).first()?.toDomain()
                ?: error("Failed to load created gist")
        }

    override suspend fun updateGist(
        gistId: String,
        request: UpdateGistRequest,
    ): Result<Gist> =
        runCatching {
            val header = getAuthHeader() ?: error("User is not authenticated with GitHub")
            val filesPayload =
                request.files.mapValues { (_, update) ->
                    update?.let { UpdateGistFilePayload(content = it.content, filename = it.filename) }
                }
            val requestDto =
                UpdateGistRequestDto(
                    description = request.description,
                    files = filesPayload,
                )
            val updated = gitHubGistApi.updateGist(gistId = gistId, request = requestDto, authHeader = header)
            val (gistEntity, fileEntities) = updated.toEntities()
            gistDao.upsertGistWithFiles(gistEntity, fileEntities)
            gistDao.getGistById(updated.id).first()?.toDomain()
                ?: error("Failed to load updated gist")
        }

    override suspend fun deleteGist(gistId: String): Result<Unit> =
        runCatching {
            val header = getAuthHeader() ?: error("User is not authenticated with GitHub")
            try {
                gitHubGistApi.deleteGist(gistId = gistId, authHeader = header)
            } catch (e: Exception) {
                // If it's already deleted (404), we still want to remove it locally
                if (e.message?.contains("404") != true) {
                    throw e
                }
            }
            gistDao.deleteGistById(gistId)
        }

    override suspend fun importGistFileToSnippet(
        gistId: String,
        filename: String,
    ): Result<Snippet> =
        runCatching {
            val gist =
                gistDao.getGistById(gistId).first()?.toDomain()
                    ?: error("Gist not found in cache")
            val file =
                gist.files.find { it.filename == filename }
                    ?: error("File '$filename' not found in gist")

            val title = gist.description?.takeIf { it.isNotBlank() } ?: filename
            val draft =
                SnippetDraft(
                    code = file.content,
                    title = title,
                    language = file.language?.lowercase(),
                    source = SnippetSource.URL,
                    sourceUrl = gist.htmlUrl,
                )
            val snippetId = snippetRepository.saveSnippet(draft = draft, isSaved = true)
            snippetRepository.getSnippetSync(snippetId)
                ?: error("Failed to retrieve imported snippet")
        }

    override suspend fun importAllGistFilesToSnippets(gistId: String): Result<List<Snippet>> =
        runCatching {
            val gist =
                gistDao.getGistById(gistId).first()?.toDomain()
                    ?: error("Gist not found in cache")
            gist.files.map { file ->
                val draft =
                    SnippetDraft(
                        code = file.content,
                        title = file.filename,
                        language = file.language?.lowercase(),
                        source = SnippetSource.URL,
                        sourceUrl = gist.htmlUrl,
                    )
                val snippetId = snippetRepository.saveSnippet(draft = draft, isSaved = true)
                snippetRepository.getSnippetSync(snippetId)
                    ?: error("Failed to retrieve imported snippet for ${file.filename}")
            }
        }

    override suspend fun exportSnippetToGist(
        snippetId: Long,
        isPublic: Boolean,
    ): Result<Gist> =
        runCatching {
            val snippet =
                snippetRepository.getSnippetSync(snippetId)
                    ?: error("Snippet $snippetId not found")

            val extension =
                when (snippet.language?.lowercase()) {
                    "kotlin" -> "kt"
                    "java" -> "java"
                    "python" -> "py"
                    "javascript", "js" -> "js"
                    "typescript", "ts" -> "ts"
                    "rust" -> "rs"
                    "swift" -> "swift"
                    "go" -> "go"
                    "json" -> "json"
                    "html" -> "html"
                    "css" -> "css"
                    "markdown", "md" -> "md"
                    "sql" -> "sql"
                    else -> "txt"
                }

            val sanitizedTitle =
                snippet.title
                    .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    .trim('_')
                    .ifBlank { "snippet" }
            val filename = "$sanitizedTitle.$extension"

            val request =
                CreateGistRequest(
                    description = snippet.title,
                    isPublic = isPublic,
                    files = mapOf(filename to snippet.code),
                )
            createGist(request).getOrThrow()
        }
}
