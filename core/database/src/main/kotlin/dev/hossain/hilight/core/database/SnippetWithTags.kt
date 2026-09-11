package dev.hossain.hilight.core.database

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

/**
 * Room database relation aggregate combining a [SnippetEntity] with all its associated [TagEntity] records.
 *
 * Mapped via [Junction] through [SnippetTagCrossRef].
 *
 * @property snippet The parent snippet record.
 * @property tags The list of tags associated with this snippet.
 */
data class SnippetWithTags(
    @Embedded val snippet: SnippetEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy =
            Junction(
                value = SnippetTagCrossRef::class,
                parentColumn = "snippetId",
                entityColumn = "tagId",
            ),
    )
    val tags: List<TagEntity> = emptyList(),
)
