package dev.hossain.hilight.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The primary Room database for HiLight.
 *
 * Persists code snippets, tags, many-to-many associations, full-text search indexes,
 * and cached GitHub Gists.
 * Uses [Converters] for enum serialization and exports schema to `schemas/`.
 */
@Database(
    entities = [
        SnippetEntity::class,
        TagEntity::class,
        SnippetTagCrossRef::class,
        SnippetFts::class,
        GistEntity::class,
        GistFileEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class HiLightDatabase : RoomDatabase() {
    /**
     * Provides data access operations for code snippets, recents pruning, and tags.
     */
    abstract fun snippetDao(): SnippetDao

    /**
     * Provides data access operations for GitHub Gists and their files.
     */
    abstract fun gistDao(): GistDao

    /**
     * Provides data access operations for persisted AI chat threads and messages.
     */
    abstract fun chatDao(): ChatDao

    companion object {
        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `gists` (
                            `id` TEXT NOT NULL,
                            `description` TEXT,
                            `isPublic` INTEGER NOT NULL,
                            `htmlUrl` TEXT NOT NULL,
                            `ownerLogin` TEXT NOT NULL,
                            `ownerAvatarUrl` TEXT,
                            `createdAt` INTEGER NOT NULL,
                            `updatedAt` INTEGER NOT NULL,
                            `filesCount` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent(),
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `gist_files` (
                            `gistId` TEXT NOT NULL,
                            `filename` TEXT NOT NULL,
                            `language` TEXT,
                            `rawUrl` TEXT,
                            `size` INTEGER NOT NULL,
                            `content` TEXT NOT NULL,
                            PRIMARY KEY(`gistId`, `filename`),
                            FOREIGN KEY(`gistId`) REFERENCES `gists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                        )
                        """.trimIndent(),
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_gist_files_gistId` ON `gist_files` (`gistId`)",
                    )
                }
            }

        val MIGRATION_2_3 =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `chat_threads` (
                            `id` TEXT NOT NULL,
                            `title` TEXT NOT NULL,
                            `language` TEXT,
                            `isPinned` INTEGER NOT NULL,
                            `createdAt` INTEGER NOT NULL,
                            `updatedAt` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent(),
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_chat_threads_isPinned_updatedAt` ON `chat_threads` (`isPinned`, `updatedAt`)",
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `chat_messages` (
                            `id` TEXT NOT NULL,
                            `threadId` TEXT NOT NULL,
                            `role` TEXT NOT NULL,
                            `content` TEXT NOT NULL,
                            `timestamp` INTEGER NOT NULL,
                            `sequenceOrder` INTEGER NOT NULL,
                            PRIMARY KEY(`id`),
                            FOREIGN KEY(`threadId`) REFERENCES `chat_threads`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                        )
                        """.trimIndent(),
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_chat_messages_threadId_sequenceOrder` ON `chat_messages` (`threadId`, `sequenceOrder`)",
                    )
                }
            }
    }
}
