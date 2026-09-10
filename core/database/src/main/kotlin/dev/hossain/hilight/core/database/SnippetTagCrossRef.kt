package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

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
