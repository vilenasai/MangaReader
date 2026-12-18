package com.example.mangareader.presentation.favorites

import com.example.mangareader.domain.model.Manga

data class FavoritesUiState(
    val favorites: List<Manga> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

sealed interface FavoritesEvent {
    data class AddFavorite(val manga: Manga) : FavoritesEvent
    data class RemoveFavorite(val manga: Manga) : FavoritesEvent
}
