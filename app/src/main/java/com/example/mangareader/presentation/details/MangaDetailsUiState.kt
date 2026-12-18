package com.example.mangareader.presentation.details

import com.example.mangareader.domain.model.Manga

data class MangaDetailsUiState(
    val manga: Manga? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface MangaDetailsEvent {
    data class LoadManga(val manga: Manga) : MangaDetailsEvent
    data object ToggleFavorite : MangaDetailsEvent
}
