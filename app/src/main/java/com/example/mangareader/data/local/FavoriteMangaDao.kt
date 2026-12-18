package com.example.mangareader.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMangaDao {

    @Query("SELECT * FROM favorite_manga ORDER BY title ASC")
    fun getAllFavorites(): Flow<List<FavoriteMangaEntity>>

    @Query("SELECT * FROM favorite_manga WHERE id = :mangaId LIMIT 1")
    suspend fun getFavoriteById(
        mangaId: String
    ): FavoriteMangaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(
        manga: FavoriteMangaEntity
    )

    @Delete
    suspend fun removeFavorite(
        manga: FavoriteMangaEntity
    )

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_manga WHERE id = :mangaId)")
    suspend fun isFavorite(
        mangaId: String
    ): Boolean
}
