package com.example.mangareader.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangareader.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.getFavorites()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Не удалось загрузить избранное"
                        )
                    }
                }
                .collect { favorites ->
                    _uiState.update {
                        it.copy(
                            favorites = favorites,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun onEvent(event: FavoritesEvent) {
        when (event) {
            is FavoritesEvent.AddFavorite -> {
                viewModelScope.launch {
                    try {
                        repository.addFavorite(event.manga)
                    } catch (e: Exception) {
                        _uiState.update {
                            it.copy(
                                error = e.message ?: "Не удалось добавить мангу"
                            )
                        }
                    }
                }
            }

            is FavoritesEvent.RemoveFavorite -> {
                viewModelScope.launch {
                    try {
                        repository.removeFavorite(event.manga)
                    } catch (e: Exception) {
                        _uiState.update {
                            it.copy(
                                error = e.message ?: "Не удалось удалить мангу"
                            )
                        }
                    }
                }
            }
        }
    }

    fun addFavorite(manga: com.example.mangareader.domain.model.Manga) {
        onEvent(FavoritesEvent.AddFavorite(manga))
    }

    fun removeFavorite(manga: com.example.mangareader.domain.model.Manga) {
        onEvent(FavoritesEvent.RemoveFavorite(manga))
    }

    fun isFavorite(
        mangaId: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.isFavorite(mangaId))
        }
    }
}
