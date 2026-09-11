package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room database entity representing a snippet tag or category.
 *
 * Tags are normalized and uniquely constrained by [name] so that multiple snippets can reference
 * the same tag record via [SnippetTagCrossRef].
 *
 * @property id Auto-generated primary key identifier for the tag.
 * @property name Unique name identifier for the tag (e.g. `"kotlin"`, `"compose"`, `"ai-chat"`).
 */
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)],
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
)
