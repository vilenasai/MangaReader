package com.example.mangareader.domain.model

data class Manga(
    val id: String,
    val title: String,
    val description: String,
    val coverUrl: String?,
    val author: String,
    val genres: List<String>,
    val status: String,
    val year: Int?
)