
package com.example.mangareader.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MangaResponseDto(
    val data: List<MangaDto>,
    val links: MangaLinksDto?,
    val meta: MangaMetaDto?
)

data class MangaDto(
    val id: Int,
    val name: String?,
    @SerializedName("rus_name")
    val rusName: String?,
    @SerializedName("eng_name")
    val engName: String?,
    @SerializedName("slug_url")
    val slugUrl: String?,
    val cover: MangaCoverDto?,
    val status: MangaStatusDto?,
    @SerializedName("releaseDateString")
    val releaseDateString: String?
)

data class MangaCoverDto(
    val thumbnail: String?,
    val default: String?,
    val md: String?
)

data class MangaStatusDto(
    val id: Int?,
    val label: String?
)

data class MangaLinksDto(
    val next: String?
)

data class MangaMetaDto(
    @SerializedName("current_page")
    val currentPage: Int?,
    @SerializedName("has_next_page")
    val hasNextPage: Boolean?
)
