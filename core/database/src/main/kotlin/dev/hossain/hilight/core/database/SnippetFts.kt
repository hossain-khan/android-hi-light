package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.Fts4

/**
 * Room entity representing SQLite FTS4 (Full-Text Search) shadow table for [SnippetEntity].
 *
 * Backed by an external content table (`contentEntity = SnippetEntity::class`), enabling fast prefix,
 * token, and full-text keyword matching across snippet titles and source code bodies.
 *
 * @property title Indexed snippet title.
 * @property code Indexed snippet source code content.
 */
@Entity(tableName = "snippets_fts")
@Fts4(contentEntity = SnippetEntity::class)
data class SnippetFts(
    val title: String,
    val code: String,
)
