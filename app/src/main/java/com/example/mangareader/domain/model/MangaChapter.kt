package com.example.mangareader.domain.model

data class MangaChapter(
    val id: String,
    val mangaId: String,
    val title: String,
    val chapterNumber: String?,
    val pagesCount: Int
)
