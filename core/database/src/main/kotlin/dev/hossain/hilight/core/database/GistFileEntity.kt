package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "gist_files",
    primaryKeys = ["gistId", "filename"],
    foreignKeys = [
        ForeignKey(
            entity = GistEntity::class,
            parentColumns = ["id"],
            childColumns = ["gistId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["gistId"])],
)
data class GistFileEntity(
    val gistId: String,
    val filename: String,
    val language: String?,
    val rawUrl: String?,
    val size: Long,
    val content: String,
)
