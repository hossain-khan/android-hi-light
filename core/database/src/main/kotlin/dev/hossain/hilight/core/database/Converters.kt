package dev.hossain.hilight.core.database

import androidx.room.TypeConverter
import dev.hossain.hilight.core.model.ChatRole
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

    /**
     * Converts a [ChatRole] enum to its String representation for database storage.
     */
    @TypeConverter
    fun fromChatRole(role: ChatRole): String = role.name

    /**
     * Converts a database String back to a [ChatRole] enum, falling back to [ChatRole.USER] if unknown.
     */
    @TypeConverter
    fun toChatRole(value: String): ChatRole =
        runCatching {
            ChatRole.valueOf(value)
        }.getOrDefault(ChatRole.USER)
}
