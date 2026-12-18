package com.example.mangareader.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MangaDao {

    @Query("SELECT * FROM manga_cache ORDER BY title ASC")
    fun getAllManga(): Flow<List<MangaEntity>>

    @Query("SELECT * FROM manga_cache WHERE id = :mangaId LIMIT 1")
    suspend fun getMangaById(mangaId: String): MangaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(manga: List<MangaEntity>)

    @Query("DELETE FROM manga_cache")
    suspend fun clearCache()

    @Transaction
    suspend fun replaceAll(manga: List<MangaEntity>) {
        clearCache()
        insertAll(manga)
    }

    @Query("SELECT COUNT(*) FROM manga_cache")
    suspend fun getCount(): Int
}
