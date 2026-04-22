package cz.cvut.fel.zan_diepoond.data.remote.dto

import com.squareup.moshi.Json

/**
 * Odpověď na vyhledávání filmů.
 * GET /search/movie?query={query}
 *
 * TMDB vrací paginovaný seznam - my v první verzi jen bereme page 1.
 */
data class SearchResponseDto(
    val page: Int,

    @Json(name = "total_pages")
    val totalPages: Int,

    @Json(name = "total_results")
    val totalResults: Int,

    val results: List<SearchResultDto>
)

/**
 * Jeden film ve výsledku vyhledávání.
 * Narozdíl od MovieDto neobsahuje plné `genres`, jen genre_ids.
 */
data class SearchResultDto(
    val id: Int,
    val title: String,
    val overview: String?,

    @Json(name = "poster_path")
    val posterPath: String?,

    @Json(name = "release_date")
    val releaseDate: String?,

    @Json(name = "genre_ids")
    val genreIds: List<Int> = emptyList()
)