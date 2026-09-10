package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.Fts4

@Entity(tableName = "snippets_fts")
@Fts4(contentEntity = SnippetEntity::class)
data class SnippetFts(
    val title: String,
    val code: String,
)
