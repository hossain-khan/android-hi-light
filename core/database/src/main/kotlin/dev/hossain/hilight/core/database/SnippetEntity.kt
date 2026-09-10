package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.hossain.hilight.core.model.SnippetSource

@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val code: String,
    val language: String?,
    val detectedLanguage: String?,
    val source: SnippetSource,
    val sourceUrl: String?,
    val isSaved: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val lastViewedAt: Long,
)
