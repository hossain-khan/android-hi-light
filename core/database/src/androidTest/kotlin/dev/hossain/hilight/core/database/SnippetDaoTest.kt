package dev.hossain.hilight.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.model.SnippetSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SnippetDaoTest {
    private lateinit var database: HiLightDatabase
    private lateinit var dao: SnippetDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, HiLightDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.snippetDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun ftsFindsSnippet_byWordInCode() =
        runTest {
            val snippetId =
                dao.insertSnippet(
                    SnippetEntity(
                        title = "Common Algorithm",
                        code = "fun binarySearchAlgorithm() = 42",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        lastViewedAt = 1000L,
                    ),
                )

            val results = dao.searchSnippets("binarySearchAlgorithm", isSaved = false).first()
            assertThat(results).hasSize(1)
            assertThat(results.first().snippet.id).isEqualTo(snippetId)
        }

    @Test
    fun ftsFindsSnippet_byWordInTitle() =
        runTest {
            val snippetId =
                dao.insertSnippet(
                    SnippetEntity(
                        title = "QuicksortImplementation",
                        code = "val x = 1",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = true,
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        lastViewedAt = 1000L,
                    ),
                )

            val results = dao.searchSnippets("QuicksortImplementation", isSaved = true).first()
            assertThat(results).hasSize(1)
            assertThat(results.first().snippet.id).isEqualTo(snippetId)
        }

    @Test
    fun ftsReflectsUpdateToCode_withoutManualIndexMaintenance() =
        runTest {
            val snippetId =
                dao.insertSnippet(
                    SnippetEntity(
                        title = "Mutable Snippet",
                        code = "initialLegacyKeywordToken",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        lastViewedAt = 1000L,
                    ),
                )

            // Verify initial FTS search works
            val initialResults = dao.searchSnippets("initialLegacyKeywordToken", isSaved = false).first()
            assertThat(initialResults).hasSize(1)

            // Update code
            dao.updateSnippet(
                SnippetEntity(
                    id = snippetId,
                    title = "Mutable Snippet",
                    code = "brandNewFreshToken",
                    language = "kotlin",
                    detectedLanguage = null,
                    source = SnippetSource.AUTHORED,
                    sourceUrl = null,
                    isSaved = false,
                    createdAt = 1000L,
                    updatedAt = 2000L,
                    lastViewedAt = 2000L,
                ),
            )

            // Old token should not match anymore
            val oldResults = dao.searchSnippets("initialLegacyKeywordToken", isSaved = false).first()
            assertThat(oldResults).isEmpty()

            // New token matches without manual FTS sync
            val newResults = dao.searchSnippets("brandNewFreshToken", isSaved = false).first()
            assertThat(newResults).hasSize(1)
            assertThat(newResults.first().snippet.id).isEqualTo(snippetId)
        }

    @Test
    fun saveFlip_preservesIdTagsAndCreatedAt() =
        runTest {
            val snippetId =
                dao.upsertSnippetWithTags(
                    SnippetEntity(
                        title = "Recent Snippet",
                        code = "code",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.SHARED,
                        sourceUrl = "https://example.com",
                        isSaved = false,
                        createdAt = 123456L,
                        updatedAt = 123456L,
                        lastViewedAt = 123456L,
                    ),
                    tagNames = listOf("android", "compose"),
                )

            // Verify it starts in Recents
            val initialRecent = dao.getSnippetById(snippetId)
            assertThat(initialRecent).isNotNull()
            assertThat(initialRecent!!.snippet.isSaved).isFalse()
            assertThat(initialRecent.tags.map { it.name }).containsExactly("android", "compose")

            // Flip to Saved
            val flipTime = 789000L
            dao.updateSavedStatus(id = snippetId, isSaved = true, updatedAt = flipTime)

            // Verify id, tags, createdAt, provenance preserved
            val saved = dao.getSnippetById(snippetId)
            assertThat(saved).isNotNull()
            assertThat(saved!!.snippet.id).isEqualTo(snippetId)
            assertThat(saved.snippet.isSaved).isTrue()
            assertThat(saved.snippet.createdAt).isEqualTo(123456L)
            assertThat(saved.snippet.source).isEqualTo(SnippetSource.SHARED)
            assertThat(saved.snippet.sourceUrl).isEqualTo("https://example.com")
            assertThat(saved.snippet.updatedAt).isEqualTo(flipTime)
            assertThat(saved.tags.map { it.name }).containsExactly("android", "compose")
        }

    @Test
    fun prune_keepsExactly50UnsavedRows_andDeletesOldestByLastViewedAt() =
        runTest {
            // Insert 60 unsaved snippets with varying lastViewedAt
            for (i in 1..60) {
                dao.insertSnippet(
                    SnippetEntity(
                        title = "Snippet $i",
                        code = "val v = $i",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = i * 1000L,
                        updatedAt = i * 1000L,
                        lastViewedAt = i * 1000L, // 1 is oldest (1000L), 60 is newest (60000L)
                    ),
                )
            }

            // Before prune: 60 recents
            val before = dao.observeRecents().first()
            assertThat(before).hasSize(60)

            // Prune to 50
            val deletedCount = dao.pruneRecents(keepCount = 50)
            assertThat(deletedCount).isEqualTo(10)

            val after = dao.observeRecents().first()
            assertThat(after).hasSize(50)

            // Oldest 10 (timestamps 1000L .. 10000L) should be deleted
            val remainingTimestamps = after.map { it.snippet.lastViewedAt }
            assertThat(remainingTimestamps).doesNotContain(1000L)
            assertThat(remainingTimestamps).doesNotContain(10000L)
            assertThat(remainingTimestamps).contains(11000L)
            assertThat(remainingTimestamps).contains(60000L)
        }

    @Test
    fun prune_neverDeletesSavedRow_evenWhenSavedRowsAreOldest() =
        runTest {
            // Insert 5 saved snippets that are very old (e.g. timestamp 100L)
            for (i in 1..5) {
                dao.insertSnippet(
                    SnippetEntity(
                        title = "Saved $i",
                        code = "val s = $i",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = true,
                        createdAt = 100L,
                        updatedAt = 100L,
                        lastViewedAt = 100L,
                    ),
                )
            }

            // Insert 60 unsaved snippets with newer timestamps (1000L .. 60000L)
            for (i in 1..60) {
                dao.insertSnippet(
                    SnippetEntity(
                        title = "Recent $i",
                        code = "val r = $i",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = i * 1000L,
                        updatedAt = i * 1000L,
                        lastViewedAt = i * 1000L,
                    ),
                )
            }

            // Prune recents to 50
            val deletedCount = dao.pruneRecents(keepCount = 50)
            assertThat(deletedCount).isEqualTo(10)

            // Verify all 5 saved snippets are intact
            val saved = dao.observeSaved().first()
            assertThat(saved).hasSize(5)

            // Verify recents has exactly 50
            val recents = dao.observeRecents().first()
            assertThat(recents).hasSize(50)
        }

    @Test
    fun tagCrossRef_roundTrips() =
        runTest {
            val snippetId =
                dao.upsertSnippetWithTags(
                    SnippetEntity(
                        title = "Tagged Snippet",
                        code = "code",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        lastViewedAt = 1000L,
                    ),
                    tagNames = listOf("tagA", "tagB"),
                )

            val snippetWithTags = dao.getSnippetById(snippetId)
            assertThat(snippetWithTags).isNotNull()
            assertThat(snippetWithTags!!.tags.map { it.name }).containsExactly("tagA", "tagB")
        }

    @Test
    fun deleteSnippet_removesCrossRefRows() =
        runTest {
            val snippetId =
                dao.upsertSnippetWithTags(
                    SnippetEntity(
                        title = "To be deleted",
                        code = "code",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = false,
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        lastViewedAt = 1000L,
                    ),
                    tagNames = listOf("tag1", "tag2"),
                )

            assertThat(dao.getSnippetById(snippetId)?.tags).hasSize(2)

            // Delete the snippet
            dao.deleteSnippetById(snippetId)

            // Verify snippet is deleted
            assertThat(dao.getSnippetById(snippetId)).isNull()

            // Filter by tag should no longer return the deleted snippet
            val tagged = dao.filterByTag("tag1", isSaved = false).first()
            assertThat(tagged).isEmpty()
        }

    @Test
    fun restoreSnippetWithTags_afterDeletion_restoresSnippetAndTagsWithOriginalId() =
        runTest {
            val initialId =
                dao.upsertSnippetWithTags(
                    SnippetEntity(
                        id = 0L,
                        title = "Original Title",
                        code = "println(\"hello\")",
                        language = "kotlin",
                        detectedLanguage = null,
                        source = SnippetSource.AUTHORED,
                        sourceUrl = null,
                        isSaved = true,
                        createdAt = 1000L,
                        updatedAt = 2000L,
                        lastViewedAt = 3000L,
                    ),
                    listOf("tag1", "tag2"),
                )

            val beforeDelete = dao.getSnippetById(initialId)
            assertThat(beforeDelete).isNotNull()

            // Delete
            dao.deleteSnippetById(initialId)
            assertThat(dao.getSnippetById(initialId)).isNull()

            // Restore with tags
            val restoredId = dao.restoreSnippetWithTags(beforeDelete!!.snippet, listOf("tag1", "tag2"))
            assertThat(restoredId).isEqualTo(initialId)

            val afterRestore = dao.getSnippetById(initialId)
            assertThat(afterRestore).isNotNull()
            assertThat(afterRestore!!.snippet.id).isEqualTo(initialId)
            assertThat(afterRestore.snippet.title).isEqualTo("Original Title")
            assertThat(afterRestore.tags.map { it.name }).containsExactly("tag1", "tag2")
        }
}
