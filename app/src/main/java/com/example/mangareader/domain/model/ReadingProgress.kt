package com.example.mangareader.domain.model

data class ReadingProgress(
    val mangaId: String,
    val chapterId: String,
    val currentPage: Int,
    val totalPages: Int
)
