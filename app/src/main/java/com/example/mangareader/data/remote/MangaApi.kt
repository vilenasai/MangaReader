
package com.example.mangareader.data.remote

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

data class AniListRequest(
    val query: String,
    val variables: Map<String, Any>
)

data class AniListResponse(
    val data: AniListData?
)

data class AniListData(
    val Page: AniListPage?
)

data class AniListPage(
    val pageInfo: AniListPageInfo?,
    val media: List<AniListMangaDto>?
)

data class AniListPageInfo(
    val hasNextPage: Boolean
)

data class AniListMangaDto(
    val id: Int,
    val title: AniListTitleDto?,
    val description: String?,
    val coverImage: AniListCoverDto?,
    val status: String?,
    val startDate: AniListDateDto?,
    val genres: List<String>?
)

data class AniListTitleDto(
    val romaji: String?,
    val english: String?,
    val native: String?
)

data class AniListCoverDto(
    val large: String?,
    val extraLarge: String?
)

data class AniListDateDto(
    val year: Int?
)

interface MangaApi {

    @Headers(
        "Content-Type: application/json",
        "Accept: application/json"
    )
    @POST(".")
    suspend fun getManga(
        @Body request: AniListRequest
    ): AniListResponse
}
