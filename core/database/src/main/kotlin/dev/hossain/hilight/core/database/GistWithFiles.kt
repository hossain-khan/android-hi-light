package dev.hossain.hilight.core.database

import androidx.room.Embedded
import androidx.room.Relation
import dev.hossain.hilight.core.model.Gist
import dev.hossain.hilight.core.model.GistFile
import dev.hossain.hilight.core.model.GistOwner

data class GistWithFiles(
    @Embedded val gist: GistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "gistId",
    )
    val files: List<GistFileEntity>,
) {
    fun toDomain(): Gist =
        Gist(
            id = gist.id,
            description = gist.description,
            isPublic = gist.isPublic,
            htmlUrl = gist.htmlUrl,
            createdAt = gist.createdAt,
            updatedAt = gist.updatedAt,
            owner =
                GistOwner(
                    login = gist.ownerLogin,
                    avatarUrl = gist.ownerAvatarUrl,
                ),
            files =
                files.map { file ->
                    GistFile(
                        filename = file.filename,
                        language = file.language,
                        rawUrl = file.rawUrl,
                        size = file.size,
                        content = file.content,
                    )
                },
            filesCount = gist.filesCount,
        )
}
