package dev.hossain.hilight.core.database

import androidx.room.TypeConverter
import dev.hossain.hilight.core.model.SnippetSource

/**
 * Room [TypeConverter] definitions for mapping domain model types to SQLite primitives.
 */
class Converters {
    /**
     * Converts a [SnippetSource] enum to its String representation for database storage.
     */
    @TypeConverter
    fun fromSnippetSource(source: SnippetSource): String = source.name

    /**
     * Converts a database String back to a [SnippetSource] enum, falling back to [SnippetSource.AUTHORED] if unknown.
     */
    @TypeConverter
    fun toSnippetSource(value: String): SnippetSource =
        runCatching {
            SnippetSource.valueOf(value)
        }.getOrDefault(SnippetSource.AUTHORED)
}
