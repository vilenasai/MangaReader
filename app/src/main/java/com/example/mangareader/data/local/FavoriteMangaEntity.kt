package com.example.mangareader.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mangareader.domain.model.Manga

@Entity(tableName = "favorite_manga")
data class FavoriteMangaEntity(

    @PrimaryKey
    val id: String,

    val title: String,
    val description: String,
    val coverUrl: String?,
    val author: String,
    val genres: String,
    val status: String,
    val year: Int?
) {
    fun toManga(): Manga {
        return Manga(
            id = id,
            title = title,
            description = description,
            coverUrl = coverUrl,
            author = author,
            genres = genres
                .split("|")
                .filter { it.isNotBlank() },
            status = status,
            year = year
        )
    }

    companion object {
        fun fromManga(manga: Manga): FavoriteMangaEntity {
            return FavoriteMangaEntity(
                id = manga.id,
                title = manga.title,
                description = manga.description,
                coverUrl = manga.coverUrl,
                author = manga.author,
                genres = manga.genres.joinToString("|"),
                status = manga.status,
                year = manga.year
            )
        }
    }
}
