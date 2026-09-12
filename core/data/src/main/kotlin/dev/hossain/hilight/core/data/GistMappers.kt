package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.database.GistEntity
import dev.hossain.hilight.core.database.GistFileEntity
import dev.hossain.hilight.core.network.model.GitHubGistDto
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun parseIso8601ToEpoch(isoString: String?): Long {
    if (isoString.isNullOrBlank()) return System.currentTimeMillis()
    return runCatching {
        val format =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
        format.parse(isoString)?.time ?: System.currentTimeMillis()
    }.getOrDefault(System.currentTimeMillis())
}

fun GitHubGistDto.toEntities(): Pair<GistEntity, List<GistFileEntity>> {
    val gistEntity =
        GistEntity(
            id = id,
            description = description,
            isPublic = isPublic,
            htmlUrl = htmlUrl,
            ownerLogin = owner?.login ?: "unknown",
            ownerAvatarUrl = owner?.avatarUrl,
            createdAt = parseIso8601ToEpoch(createdAt),
            updatedAt = parseIso8601ToEpoch(updatedAt),
            filesCount = files.size,
        )
    val fileEntities =
        files.values.map { file ->
            GistFileEntity(
                gistId = id,
                filename = file.filename,
                language = file.language,
                rawUrl = file.rawUrl,
                size = file.size,
                content = file.content,
            )
        }
    return gistEntity to fileEntities
}
