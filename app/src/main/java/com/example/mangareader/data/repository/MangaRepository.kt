package com.example.mangareader.data.repository

import com.example.mangareader.data.local.MangaDao
import com.example.mangareader.data.local.MangaEntity
import com.example.mangareader.data.remote.AniListRequest
import com.example.mangareader.data.remote.MangaApi
import com.example.mangareader.domain.model.Manga
import com.example.mangareader.domain.result.Result
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

data class MangaPage(
    val mangaList: List<Manga>,
    val hasNextPage: Boolean
)

class MangaRepository(
    private val api: MangaApi,
    private val mangaDao: MangaDao
) {

    suspend fun getMangaById(mangaId: String): Manga? {
        return mangaDao.getMangaById(mangaId)?.toManga()
    }

    suspend fun getCachedManga(
        query: String? = null
    ): List<Manga> {
        val cached = mangaDao.getAllManga()
            .first()
            .map { it.toManga() }

        return if (query.isNullOrBlank()) {
            cached
        } else {
            cached.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.genres.any { genre ->
                            genre.contains(query, ignoreCase = true)
                        }
            }
        }
    }

    suspend fun refreshManga(
        query: String? = null,
        page: Int = 1
    ): Result<MangaPage> {
        return try {
            val graphQLQuery = """
                query (
                    ${'$'}page: Int!,
                    ${'$'}search: String
                ) {
                    Page(page: ${'$'}page, perPage: 20) {
                        pageInfo {
                            hasNextPage
                        }
                        media(
                            type: MANGA,
                            search: ${'$'}search,
                            sort: POPULARITY_DESC
                        ) {
                            id
                            title {
                                romaji
                                english
                                native
                            }
                            description(asHtml: false)
                            coverImage {
                                large
                                extraLarge
                            }
                            status
                            startDate {
                                year
                            }
                            genres
                        }
                    }
                }
            """.trimIndent()

            val variables = mutableMapOf<String, Any>(
                "page" to page
            )

            query?.takeIf { it.isNotBlank() }?.let {
                variables["search"] = it
            }

            val response = api.getManga(
                AniListRequest(
                    query = graphQLQuery,
                    variables = variables
                )
            )

            val pageData = response.data?.Page

            val mangaList = pageData?.media.orEmpty().map { manga ->
                Manga(
                    id = manga.id.toString(),
                    title = manga.title?.english
                        ?: manga.title?.romaji
                        ?: manga.title?.native
                        ?: "Без названия",
                    description = manga.description.orEmpty(),
                    coverUrl = manga.coverImage?.extraLarge
                        ?: manga.coverImage?.large,
                    author = "",
                    genres = manga.genres.orEmpty(),
                    status = manga.status ?: "Неизвестно",
                    year = manga.startDate?.year
                )
            }

            if (query.isNullOrBlank() && page == 1) {
                mangaDao.replaceAll(
                    mangaList.map { MangaEntity.fromManga(it) }
                )
            } else {
                mangaDao.insertAll(
                    mangaList.map { MangaEntity.fromManga(it) }
                )
            }

            Result.Success(
                MangaPage(
                    mangaList = mangaList,
                    hasNextPage = pageData?.pageInfo?.hasNextPage ?: false
                )
            )
        } catch (e: IOException) {
            Result.Error(
                message = "Нет подключения к интернету",
                cause = e
            )
        } catch (e: HttpException) {
            Result.Error(
                message = "Ошибка сервера: ${e.code()}",
                cause = e
            )
        } catch (e: Exception) {
            Result.Error(
                message = e.message ?: "Не удалось загрузить мангу",
                cause = e
            )
        }
    }

    suspend fun getManga(
        query: String? = null,
        page: Int = 1
    ): Result<MangaPage> {
        val cached = getCachedManga(query)

        return when (val result = refreshManga(query, page)) {
            is Result.Success -> result

            is Result.Error -> {
                if (cached.isNotEmpty()) {
                    Result.Success(
                        MangaPage(
                            mangaList = cached,
                            hasNextPage = false
                        )
                    )
                } else {
                    result
                }
            }
        }
    }
}
