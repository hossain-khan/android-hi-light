package dev.hossain.hilight.core.model

/**
 * Domain model representing a tag/category label attached to snippets.
 *
 * @property id Unique tag ID.
 * @property name Tag name (case-sensitive unique label).
 */
data class Tag(
    val id: Long = 0,
    val name: String,
)
