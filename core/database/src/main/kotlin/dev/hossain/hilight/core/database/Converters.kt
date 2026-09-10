package dev.hossain.hilight.core.database

import androidx.room.TypeConverter
import dev.hossain.hilight.core.model.SnippetSource

class Converters {
    @TypeConverter
    fun fromSnippetSource(source: SnippetSource): String = source.name

    @TypeConverter
    fun toSnippetSource(value: String): SnippetSource =
        runCatching {
            SnippetSource.valueOf(value)
        }.getOrDefault(SnippetSource.AUTHORED)
}
