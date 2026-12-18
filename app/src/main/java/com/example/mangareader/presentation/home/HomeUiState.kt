package com.example.mangareader.presentation.home

import com.example.mangareader.domain.model.Manga

data class HomeUiState(
    val mangaList: List<Manga> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasNextPage: Boolean = true,
    val currentPage: Int = 1,
    val error: String? = null,
    val searchQuery: String = "",
    val isOffline: Boolean = false
)

sealed interface HomeEvent {
    data class SearchQueryChanged(val query: String) : HomeEvent
    data object Search : HomeEvent
    data object LoadPopular : HomeEvent
    data object LoadMore : HomeEvent
    data object Retry : HomeEvent
}
