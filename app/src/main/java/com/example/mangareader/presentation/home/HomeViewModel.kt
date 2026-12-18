package com.example.mangareader.presentation.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mangareader.data.repository.MangaRepository
import com.example.mangareader.domain.result.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: MangaRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val SEARCH_QUERY_KEY = "searchQuery"
    }

    private val initialQuery: String =
        savedStateHandle[SEARCH_QUERY_KEY] ?: ""

    private val _uiState = MutableStateFlow(
        HomeUiState(searchQuery = initialQuery)
    )

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        if (initialQuery.isBlank()) {
            onEvent(HomeEvent.LoadPopular)
        } else {
            searchManga()
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.SearchQueryChanged -> {
                savedStateHandle[SEARCH_QUERY_KEY] = event.query

                _uiState.update {
                    it.copy(searchQuery = event.query)
                }
            }

            HomeEvent.Search -> searchManga()

            HomeEvent.LoadPopular -> {
                savedStateHandle[SEARCH_QUERY_KEY] = ""
                _uiState.update {
                    it.copy(searchQuery = "")
                }
                loadManga()
            }

            HomeEvent.LoadMore -> loadMore()

            HomeEvent.Retry -> {
                if (_uiState.value.searchQuery.isBlank()) {
                    loadManga()
                } else {
                    searchManga()
                }
            }
        }
    }

    private fun loadManga() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    error = null,
                    isOffline = false,
                    currentPage = 1,
                    hasNextPage = true
                )
            }

            try {
                val cached = repository.getCachedManga()

                if (cached.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            mangaList = cached,
                            isLoading = true,
                            error = null
                        )
                    }
                }

                when (val result = repository.refreshManga(page = 1)) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                mangaList = result.data.mangaList,
                                currentPage = 1,
                                hasNextPage = result.data.hasNextPage,
                                isLoading = false,
                                error = null,
                                isOffline = false
                            )
                        }
                    }

                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = if (cached.isEmpty()) {
                                    result.message
                                } else {
                                    null
                                },
                                isOffline = true,
                                hasNextPage = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Не удалось загрузить каталог",
                        isOffline = true,
                        hasNextPage = false
                    )
                }
            }
        }
    }

    private fun searchManga() {
        val query = _uiState.value.searchQuery

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    error = null,
                    isOffline = false,
                    currentPage = 1,
                    hasNextPage = true
                )
            }

            try {
                val cached = repository.getCachedManga(
                    query = query.ifBlank { null }
                )

                if (cached.isNotEmpty()) {
                    _uiState.update {
                        it.copy(
                            mangaList = cached,
                            isLoading = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(mangaList = emptyList())
                    }
                }

                when (
                    val result = repository.refreshManga(
                        query = query.ifBlank { null },
                        page = 1
                    )
                ) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                mangaList = result.data.mangaList,
                                currentPage = 1,
                                hasNextPage = result.data.hasNextPage,
                                isLoading = false,
                                error = null,
                                isOffline = false
                            )
                        }
                    }

                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                mangaList = cached,
                                isLoading = false,
                                error = if (cached.isEmpty()) {
                                    result.message
                                } else {
                                    null
                                },
                                isOffline = true,
                                hasNextPage = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Не удалось выполнить поиск",
                        isOffline = true,
                        hasNextPage = false
                    )
                }
            }
        }
    }

    private fun loadMore() {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isLoadingMore ||
            !state.hasNextPage
        ) {
            return
        }

        viewModelScope.launch {
            val nextPage = _uiState.value.currentPage + 1
            val query = _uiState.value.searchQuery

            _uiState.update {
                it.copy(
                    isLoadingMore = true,
                    error = null
                )
            }

            when (
                val result = repository.refreshManga(
                    query = query.ifBlank { null },
                    page = nextPage
                )
            ) {
                is Result.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            mangaList = (
                                    current.mangaList + result.data.mangaList
                                    ).distinctBy { manga -> manga.id },
                            currentPage = nextPage,
                            hasNextPage = result.data.hasNextPage,
                            isLoadingMore = false,
                            error = null,
                            isOffline = false
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            error = result.message,
                            isOffline = true
                        )
                    }
                }
            }
        }
    }
}
