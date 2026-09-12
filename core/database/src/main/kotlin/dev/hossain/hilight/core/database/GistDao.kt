package dev.hossain.hilight.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GistDao {
    @Transaction
    @Query("SELECT * FROM gists ORDER BY updatedAt DESC")
    fun getGists(): Flow<List<GistWithFiles>>

    @Transaction
    @Query("SELECT * FROM gists WHERE id = :gistId")
    fun getGistById(gistId: String): Flow<GistWithFiles?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGist(gist: GistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<GistFileEntity>)

    @Query("DELETE FROM gist_files WHERE gistId = :gistId")
    suspend fun deleteFilesForGist(gistId: String)

    @Transaction
    suspend fun upsertGistWithFiles(
        gist: GistEntity,
        files: List<GistFileEntity>,
    ) {
        insertGist(gist)
        deleteFilesForGist(gist.id)
        insertFiles(files)
    }

    @Transaction
    suspend fun replaceAllGists(gistsWithFiles: List<Pair<GistEntity, List<GistFileEntity>>>) {
        clearAllGists()
        for ((gist, files) in gistsWithFiles) {
            insertGist(gist)
            insertFiles(files)
        }
    }

    @Query("DELETE FROM gists WHERE id = :gistId")
    suspend fun deleteGistById(gistId: String)

    @Query("DELETE FROM gists")
    suspend fun clearAllGists()
}
