package com.example.mangareader.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangareader.data.repository.FavoriteRepository
import com.example.mangareader.domain.model.Manga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MangaDetailsViewModel(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MangaDetailsUiState())
    val uiState: StateFlow<MangaDetailsUiState> = _uiState.asStateFlow()

    fun onEvent(event: MangaDetailsEvent) {
        when (event) {
            is MangaDetailsEvent.LoadManga -> {
                loadManga(event.manga)
            }

            MangaDetailsEvent.ToggleFavorite -> {
                toggleFavorite()
            }
        }
    }

    private fun loadManga(manga: Manga) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    manga = manga,
                    isLoading = true,
                    error = null
                )
            }

            try {
                val isFavorite = favoriteRepository.isFavorite(manga.id)

                _uiState.update {
                    it.copy(
                        manga = manga,
                        isFavorite = isFavorite,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        manga = manga,
                        isLoading = false,
                        error = e.message ?: "Не удалось загрузить информацию"
                    )
                }
            }
        }
    }

    private fun toggleFavorite() {
        val manga = _uiState.value.manga ?: return

        viewModelScope.launch {
            try {
                if (_uiState.value.isFavorite) {
                    favoriteRepository.removeFavorite(manga)
                } else {
                    favoriteRepository.addFavorite(manga)
                }

                _uiState.update {
                    it.copy(isFavorite = !it.isFavorite)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message ?: "Не удалось изменить избранное"
                    )
                }
            }
        }
    }
}
