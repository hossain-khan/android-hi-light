package dev.hossain.hilight.core.data

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.testing.FakeSnippetDao
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SnippetRepositoryTest {
    private lateinit var fakeDao: FakeSnippetDao
    private lateinit var repository: SnippetRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        fakeDao = FakeSnippetDao()
        repository =
            SnippetRepositoryImpl(
                snippetDao = fakeDao,
                ioDispatcher = testDispatcher,
            )
    }

    @Test
    fun saveSnippet_entityToDomainMapping() =
        runTest(testDispatcher) {
            val draft =
                SnippetDraft(
                    code = "fun hello() = println(\"Hi\")",
                    title = "Hello Function",
                    language = "kotlin",
                    source = SnippetSource.AUTHORED,
                    sourceUrl = "https://example.com/hello",
                )

            val snippetId =
                repository.saveSnippet(
                    draft = draft,
                    tags = listOf("intro", "kotlin"),
                    isSaved = true,
                )

            repository.saved.test {
                val list = awaitItem()
                assertThat(list).hasSize(1)
                val snippet = list.first()
                assertThat(snippet.id).isEqualTo(snippetId)
                assertThat(snippet.title).isEqualTo("Hello Function")
                assertThat(snippet.code).isEqualTo("fun hello() = println(\"Hi\")")
                assertThat(snippet.language).isEqualTo("kotlin")
                assertThat(snippet.source).isEqualTo(SnippetSource.AUTHORED)
                assertThat(snippet.sourceUrl).isEqualTo("https://example.com/hello")
                assertThat(snippet.isSaved).isTrue()
                assertThat(snippet.tags.map { it.name }).containsExactly("intro", "kotlin")
            }
        }

    @Test
    fun saveSnippet_unsavedTriggersPruning_maintains50Cap() =
        runTest(testDispatcher) {
            // Save 55 unsaved snippets
            for (i in 1..55) {
                repository.saveSnippet(
                    draft =
                        SnippetDraft(
                            code = "val v = $i",
                            title = "Snippet $i",
                            source = SnippetSource.SHARED,
                        ),
                    isSaved = false,
                )
            }

            repository.recents.test {
                val list = awaitItem()
                // Should be capped at 50
                assertThat(list).hasSize(50)
            }
        }

    @Test
    fun setSaved_flipPreservesIdTagsAndProvenance() =
        runTest(testDispatcher) {
            val draft =
                SnippetDraft(
                    code = "code block",
                    title = "Original Title",
                    language = "python",
                    source = SnippetSource.FILE,
                    sourceUrl = "/path/to/file.py",
                )

            val snippetId =
                repository.saveSnippet(
                    draft = draft,
                    tags = listOf("python", "script"),
                    isSaved = false,
                )

            val initial = repository.getSnippetSync(snippetId)
            assertThat(initial).isNotNull()
            assertThat(initial!!.isSaved).isFalse()

            // Flip to saved
            repository.setSaved(snippetId, isSaved = true)

            val saved = repository.getSnippetSync(snippetId)
            assertThat(saved).isNotNull()
            assertThat(saved!!.id).isEqualTo(snippetId)
            assertThat(saved.isSaved).isTrue()
            assertThat(saved.source).isEqualTo(SnippetSource.FILE)
            assertThat(saved.sourceUrl).isEqualTo("/path/to/file.py")
            assertThat(saved.createdAt).isEqualTo(initial.createdAt)
            assertThat(saved.tags.map { it.name }).containsExactly("python", "script")
        }

    @Test
    fun search_findsMatchingSnippets() =
        runTest(testDispatcher) {
            repository.saveSnippet(
                draft = SnippetDraft(code = "fun binarySearch() = 1", title = "Algorithms"),
                isSaved = false,
            )
            repository.saveSnippet(
                draft = SnippetDraft(code = "fun linearSearch() = 2", title = "Basic Search"),
                isSaved = false,
            )

            repository.search("binarySearch", isSaved = false).test {
                val results = awaitItem()
                assertThat(results).hasSize(1)
                assertThat(results.first().title).isEqualTo("Algorithms")
            }

            // Search with isSaved = null searches both saved and unsaved
            repository.saveSnippet(
                draft = SnippetDraft(code = "fun binarySearchTree() = 3", title = "BST"),
                isSaved = true,
            )
            repository.search("binarySearch", isSaved = null).test {
                val results = awaitItem()
                assertThat(results).hasSize(2)
            }
        }

    @Test
    fun filterByLanguage_returnsFilteredList() =
        runTest(testDispatcher) {
            repository.saveSnippet(
                draft = SnippetDraft(code = "val x = 1", title = "Kotlin Saved", language = "kotlin"),
                isSaved = true,
            )
            repository.saveSnippet(
                draft = SnippetDraft(code = "val y = 2", title = "Kotlin Recent", language = "kotlin"),
                isSaved = false,
            )
            repository.saveSnippet(
                draft = SnippetDraft(code = "x = 1", title = "Python", language = "python"),
                isSaved = true,
            )

            repository.filterByLanguage("kotlin", isSaved = true).test {
                val results = awaitItem()
                assertThat(results).hasSize(1)
                assertThat(results.first().title).isEqualTo("Kotlin Saved")
            }

            repository.filterByLanguage("kotlin", isSaved = null).test {
                val results = awaitItem()
                assertThat(results).hasSize(2)
            }
        }

    @Test
    fun filterByTag_returnsFilteredList() =
        runTest(testDispatcher) {
            repository.saveSnippet(
                draft = SnippetDraft(code = "val x = 1", title = "Compose Saved"),
                tags = listOf("compose", "ui"),
                isSaved = true,
            )
            repository.saveSnippet(
                draft = SnippetDraft(code = "val y = 2", title = "Compose Recent"),
                tags = listOf("compose"),
                isSaved = false,
            )
            repository.saveSnippet(
                draft = SnippetDraft(code = "val z = 3", title = "Room Tip"),
                tags = listOf("database", "room"),
                isSaved = true,
            )

            repository.filterByTag("compose", isSaved = true).test {
                val results = awaitItem()
                assertThat(results).hasSize(1)
                assertThat(results.first().title).isEqualTo("Compose Saved")
            }

            repository.filterByTag("compose", isSaved = null).test {
                val results = awaitItem()
                assertThat(results).hasSize(2)
            }
        }

    @Test
    fun deleteSnippet_removesSnippet() =
        runTest(testDispatcher) {
            val snippetId =
                repository.saveSnippet(
                    draft = SnippetDraft(code = "val z = 0", title = "Temporary"),
                    isSaved = true,
                )

            assertThat(repository.getSnippetSync(snippetId)).isNotNull()

            repository.deleteSnippet(snippetId)

            assertThat(repository.getSnippetSync(snippetId)).isNull()
        }

    @Test
    fun restoreSnippet_restoresDeletedSnippetWithTags() =
        runTest(testDispatcher) {
            val snippetId =
                repository.saveSnippet(
                    draft = SnippetDraft(code = "val restoreMe = true", title = "To Restore"),
                    tags = listOf("undo", "test"),
                    isSaved = true,
                )

            val original = repository.getSnippetSync(snippetId)!!
            repository.deleteSnippet(snippetId)
            assertThat(repository.getSnippetSync(snippetId)).isNull()

            repository.restoreSnippet(original)
            val restored = repository.getSnippetSync(snippetId)

            assertThat(restored).isNotNull()
            assertThat(restored!!.title).isEqualTo("To Restore")
            assertThat(restored.code).isEqualTo("val restoreMe = true")
            assertThat(restored.tags.map { it.name }).containsExactly("undo", "test")
            assertThat(restored.isSaved).isTrue()
        }

    @Test
    fun findSavedSnippetByCode_findsMatchingSnippet() =
        runTest(testDispatcher) {
            val code = "fun compute() = 42"
            val snippetId =
                repository.saveSnippet(
                    draft = SnippetDraft(code = code, title = "Compute"),
                    isSaved = true,
                )

            val foundExact = repository.findSavedSnippetByCode(code)
            assertThat(foundExact).isNotNull()
            assertThat(foundExact?.id).isEqualTo(snippetId)

            val foundTrimmed = repository.findSavedSnippetByCode("  $code\n  ")
            assertThat(foundTrimmed).isNotNull()
            assertThat(foundTrimmed?.id).isEqualTo(snippetId)

            val foundNonExistent = repository.findSavedSnippetByCode("val other = 1")
            assertThat(foundNonExistent).isNull()
        }
}
