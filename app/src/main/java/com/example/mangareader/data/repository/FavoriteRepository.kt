package com.example.mangareader.data.repository

import com.example.mangareader.data.local.FavoriteMangaDao
import com.example.mangareader.data.local.FavoriteMangaEntity
import com.example.mangareader.domain.model.Manga
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(
    private val dao: FavoriteMangaDao
) {

    fun getFavorites(): Flow<List<Manga>> {
        return dao.getAllFavorites().map { favorites ->
            favorites.map { it.toManga() }
        }
    }

    suspend fun addFavorite(manga: Manga) {
        dao.addFavorite(
            FavoriteMangaEntity.fromManga(manga)
        )
    }

    suspend fun removeFavorite(manga: Manga) {
        dao.removeFavorite(
            FavoriteMangaEntity.fromManga(manga)
        )
    }

    suspend fun isFavorite(mangaId: String): Boolean {
        return dao.isFavorite(mangaId)
    }
}
