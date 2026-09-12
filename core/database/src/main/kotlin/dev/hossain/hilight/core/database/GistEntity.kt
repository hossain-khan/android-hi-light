package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gists")
data class GistEntity(
    @PrimaryKey val id: String,
    val description: String?,
    val isPublic: Boolean,
    val htmlUrl: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val filesCount: Int,
)
