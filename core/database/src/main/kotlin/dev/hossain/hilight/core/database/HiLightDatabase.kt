package dev.hossain.hilight.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The primary Room database for HiLight.
 *
 * Persists code snippets, tags, many-to-many associations, and full-text search indexes.
 * Uses [Converters] for enum serialization and exports schema to `schemas/`.
 */
@Database(
    entities = [
        SnippetEntity::class,
        TagEntity::class,
        SnippetTagCrossRef::class,
        SnippetFts::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class HiLightDatabase : RoomDatabase() {
    /**
     * Provides data access operations for code snippets, recents pruning, and tags.
     */
    abstract fun snippetDao(): SnippetDao
}
