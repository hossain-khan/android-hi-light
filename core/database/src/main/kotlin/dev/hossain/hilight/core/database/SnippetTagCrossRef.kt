package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Room junction entity representing the many-to-many relationship between [SnippetEntity] and [TagEntity].
 *
 * Configured with cascading deletes ([ForeignKey.CASCADE]):
 * - Deleting a snippet automatically removes its associations from `snippet_tags`.
 * - Deleting a tag automatically removes its associations from `snippet_tags`.
 *
 * @property snippetId Foreign key referencing [SnippetEntity.id].
 * @property tagId Foreign key referencing [TagEntity.id].
 */
@Entity(
    tableName = "snippet_tags",
    primaryKeys = ["snippetId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = SnippetEntity::class,
            parentColumns = ["id"],
            childColumns = ["snippetId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("snippetId"),
        Index("tagId"),
    ],
)
data class SnippetTagCrossRef(
    val snippetId: Long,
    val tagId: Long,
)
