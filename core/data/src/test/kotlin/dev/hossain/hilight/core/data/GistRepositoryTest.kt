package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.database.GistDao
import dev.hossain.hilight.core.database.GistEntity
import dev.hossain.hilight.core.database.GistFileEntity
import dev.hossain.hilight.core.database.GistWithFiles
import dev.hossain.hilight.core.datastore.GitHubAuthRepository
import dev.hossain.hilight.core.model.CreateGistRequest
import dev.hossain.hilight.core.model.GitHubAuthState
import dev.hossain.hilight.core.model.GitHubUser
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.network.GitHubGistApi
import dev.hossain.hilight.core.network.model.CreateGistRequestDto
import dev.hossain.hilight.core.network.model.GitHubGistDto
import dev.hossain.hilight.core.network.model.GitHubGistFileDto
import dev.hossain.hilight.core.network.model.GitHubGistOwnerDto
import dev.hossain.hilight.core.network.model.GitHubUserDto
import dev.hossain.hilight.core.network.model.UpdateGistRequestDto
import dev.hossain.hilight.core.testing.FakeSnippetDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GistRepositoryTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeApi: FakeGitHubGistApi
    private lateinit var fakeGistDao: FakeGistDao
    private lateinit var fakeAuthRepo: FakeGitHubAuthRepository
    private lateinit var snippetRepo: SnippetRepository
    private lateinit var gistRepo: GistRepository

    @Before
    fun setup() {
        fakeApi = FakeGitHubGistApi()
        fakeGistDao = FakeGistDao()
        fakeAuthRepo = FakeGitHubAuthRepository()
        val fakeSnippetDao = FakeSnippetDao()
        snippetRepo = SnippetRepositoryImpl(fakeSnippetDao, testDispatcher)
        gistRepo = GistRepositoryImpl(fakeApi, fakeGistDao, fakeAuthRepo, snippetRepo)
    }

    @Test
    fun saveToken_validToken_savesAuthAndReturnsUser() =
        runTest(testDispatcher) {
            fakeApi.userToReturn =
                GitHubUserDto(
                    login = "octocat",
                    name = "Mona Lisa",
                    avatarUrl = "https://avatar.url",
                    publicGists = 10,
                    totalPrivateGists = 2,
                )

            val result = gistRepo.saveToken("ghp_test123")
            assertThat(result.isSuccess).isTrue()
            val user = result.getOrThrow()
            assertThat(user.login).isEqualTo("octocat")
            assertThat(user.publicGists).isEqualTo(10)

            gistRepo.authState.test {
                val state = awaitItem()
                assertThat(state.isAuthenticated).isTrue()
                assertThat(state.token).isEqualTo("ghp_test123")
                assertThat(state.user?.login).isEqualTo("octocat")
            }
        }

    @Test
    fun saveToken_whenInitialGistSyncFails_stillSavesAuthAndSucceeds() =
        runTest(testDispatcher) {
            fakeApi.userToReturn =
                GitHubUserDto(
                    login = "octocat",
                    publicGists = 5,
                    totalPrivateGists = 1,
                )
            fakeApi.listGistsError = IllegalStateException("Network error")

            val result = gistRepo.saveToken("ghp_test123")
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrThrow().login).isEqualTo("octocat")

            gistRepo.authState.test {
                val state = awaitItem()
                assertThat(state.isAuthenticated).isTrue()
                assertThat(state.token).isEqualTo("ghp_test123")
            }
        }

    @Test
    fun refreshGists_authenticated_populatesCache() =
        runTest(testDispatcher) {
            fakeAuthRepo.setAuthenticated("ghp_test123", GitHubUser("octocat"))
            fakeApi.gistsToReturn =
                listOf(
                    GitHubGistDto(
                        id = "gist-1",
                        description = "Test Gist",
                        isPublic = true,
                        htmlUrl = "https://gist.github.com/gist-1",
                        owner = GitHubGistOwnerDto(login = "octocat"),
                        files =
                            mapOf(
                                "main.kt" to
                                    GitHubGistFileDto(
                                        filename = "main.kt",
                                        language = "Kotlin",
                                        content = "fun main() {}",
                                    ),
                            ),
                    ),
                )

            val result = gistRepo.refreshGists()
            assertThat(result.isSuccess).isTrue()

            gistRepo.gists.test {
                val gists = awaitItem()
                assertThat(gists).hasSize(1)
                val gist = gists.first()
                assertThat(gist.id).isEqualTo("gist-1")
                assertThat(gist.displayTitle).isEqualTo("Test Gist")
                assertThat(gist.files).hasSize(1)
                assertThat(gist.files.first().filename).isEqualTo("main.kt")
            }
        }

    @Test
    fun importGistFileToSnippet_validGistFile_savesToSnippetRepository() =
        runTest(testDispatcher) {
            // Seed a gist in cache
            val gistEntity =
                GistEntity(
                    id = "gist-xyz",
                    description = "Algorithm",
                    isPublic = true,
                    htmlUrl = "https://gist.github.com/gist-xyz",
                    ownerLogin = "octocat",
                    ownerAvatarUrl = null,
                    createdAt = 1000L,
                    updatedAt = 2000L,
                    filesCount = 1,
                )
            val fileEntity =
                GistFileEntity(
                    gistId = "gist-xyz",
                    filename = "BinarySearch.kt",
                    language = "Kotlin",
                    rawUrl = null,
                    size = 256,
                    content = "fun binarySearch() = true",
                )
            fakeGistDao.upsertGistWithFiles(gistEntity, listOf(fileEntity))

            val importResult = gistRepo.importGistFileToSnippet("gist-xyz", "BinarySearch.kt")
            assertThat(importResult.isSuccess).isTrue()
            val importedSnippet = importResult.getOrThrow()

            assertThat(importedSnippet.title).isEqualTo("Algorithm")
            assertThat(importedSnippet.code).isEqualTo("fun binarySearch() = true")
            assertThat(importedSnippet.language).isEqualTo("kotlin")
            assertThat(importedSnippet.source).isEqualTo(SnippetSource.URL)
            assertThat(importedSnippet.sourceUrl).isEqualTo("https://gist.github.com/gist-xyz")
            assertThat(importedSnippet.isSaved).isTrue()
        }

    @Test
    fun exportSnippetToGist_authenticated_createsRemoteGist() =
        runTest(testDispatcher) {
            fakeAuthRepo.setAuthenticated("ghp_test123", GitHubUser("octocat"))
            val snippetId =
                snippetRepo.saveSnippet(
                    SnippetDraft(
                        title = "Quick Sort",
                        code = "fun quickSort() {}",
                        language = "Kotlin",
                    ),
                    isSaved = true,
                )

            val exportResult = gistRepo.exportSnippetToGist(snippetId, isPublic = false)
            assertThat(exportResult.isSuccess).isTrue()
            val createdGist = exportResult.getOrThrow()
            assertThat(createdGist.id).isEqualTo("created-gist-id")
            assertThat(fakeApi.lastCreateRequest?.description).isEqualTo("Quick Sort")
            assertThat(fakeApi.lastCreateRequest?.isPublic).isFalse()
            assertThat(fakeApi.lastCreateRequest?.files?.keys).contains("Quick_Sort.kt")
        }
}

private class FakeGitHubGistApi : GitHubGistApi {
    var userToReturn: GitHubUserDto = GitHubUserDto("test_user")
    var gistsToReturn: List<GitHubGistDto> = emptyList()
    var listGistsError: Throwable? = null
    var lastCreateRequest: CreateGistRequestDto? = null

    override suspend fun getUserProfile(authHeader: String?): GitHubUserDto = userToReturn

    override suspend fun listGists(
        authHeader: String?,
        page: Int,
        perPage: Int,
    ): List<GitHubGistDto> {
        listGistsError?.let { throw it }
        return gistsToReturn
    }

    override suspend fun getGist(
        gistId: String,
        authHeader: String?,
    ): GitHubGistDto = gistsToReturn.find { it.id == gistId } ?: error("Not found")

    override suspend fun createGist(
        request: CreateGistRequestDto,
        authHeader: String?,
    ): GitHubGistDto {
        lastCreateRequest = request
        val files =
            request.files.mapValues { (name, payload) ->
                GitHubGistFileDto(filename = name, content = payload.content)
            }
        return GitHubGistDto(
            id = "created-gist-id",
            description = request.description,
            isPublic = request.isPublic,
            files = files,
        )
    }

    override suspend fun updateGist(
        gistId: String,
        request: UpdateGistRequestDto,
        authHeader: String?,
    ): GitHubGistDto = error("Not needed for current tests")

    override suspend fun deleteGist(
        gistId: String,
        authHeader: String?,
    ) {}
}

private class FakeGistDao : GistDao {
    private val gistsMap = mutableMapOf<String, Pair<GistEntity, List<GistFileEntity>>>()
    private val flow = MutableStateFlow<List<GistWithFiles>>(emptyList())

    private fun emit() {
        flow.value = gistsMap.values.map { GistWithFiles(it.first, it.second) }
    }

    override fun getGists(): Flow<List<GistWithFiles>> = flow.asStateFlow()

    override fun getGistById(gistId: String): Flow<GistWithFiles?> = flow.map { list -> list.find { it.gist.id == gistId } }

    override suspend fun insertGist(gist: GistEntity) {
        val currentFiles = gistsMap[gist.id]?.second ?: emptyList()
        gistsMap[gist.id] = gist to currentFiles
        emit()
    }

    override suspend fun insertFiles(files: List<GistFileEntity>) {
        if (files.isEmpty()) return
        val gistId = files.first().gistId
        val currentGist = gistsMap[gistId]?.first
        if (currentGist != null) {
            gistsMap[gistId] = currentGist to files
            emit()
        }
    }

    override suspend fun deleteFilesForGist(gistId: String) {
        val current = gistsMap[gistId]
        if (current != null) {
            gistsMap[gistId] = current.first to emptyList()
            emit()
        }
    }

    override suspend fun upsertGistWithFiles(
        gist: GistEntity,
        files: List<GistFileEntity>,
    ) {
        gistsMap[gist.id] = gist to files
        emit()
    }

    override suspend fun replaceAllGists(gistsWithFiles: List<Pair<GistEntity, List<GistFileEntity>>>) {
        gistsMap.clear()
        for ((g, f) in gistsWithFiles) {
            gistsMap[g.id] = g to f
        }
        emit()
    }

    override suspend fun deleteGistById(gistId: String) {
        gistsMap.remove(gistId)
        emit()
    }

    override suspend fun clearAllGists() {
        gistsMap.clear()
        emit()
    }
}

private class FakeGitHubAuthRepository : GitHubAuthRepository {
    private val state = MutableStateFlow(GitHubAuthState.Unauthenticated)
    override val authState: Flow<GitHubAuthState> = state.asStateFlow()

    fun setAuthenticated(
        token: String,
        user: GitHubUser,
    ) {
        state.value = GitHubAuthState(isAuthenticated = true, token = token, user = user)
    }

    override suspend fun saveAuth(
        token: String,
        user: GitHubUser,
    ) {
        state.value = GitHubAuthState(isAuthenticated = true, token = token, user = user)
    }

    override suspend fun updateGistCounts(
        publicGists: Int,
        totalPrivateGists: Int,
    ) {
        val current = state.value
        val currentUser = current.user
        if (current.isAuthenticated && currentUser != null) {
            val updatedUser =
                currentUser.copy(
                    publicGists = maxOf(currentUser.publicGists, publicGists),
                    totalPrivateGists = maxOf(currentUser.totalPrivateGists, totalPrivateGists),
                )
            state.value = current.copy(user = updatedUser)
        }
    }

    override suspend fun clearAuth() {
        state.value = GitHubAuthState.Unauthenticated
    }
}
