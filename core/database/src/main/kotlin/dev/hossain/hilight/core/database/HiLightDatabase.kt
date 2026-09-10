package dev.hossain.hilight.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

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
    abstract fun snippetDao(): SnippetDao
}
