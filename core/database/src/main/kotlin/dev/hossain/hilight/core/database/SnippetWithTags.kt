package dev.hossain.hilight.core.database

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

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
