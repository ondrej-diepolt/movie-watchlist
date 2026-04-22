package cz.cvut.fel.zan_diepoond.data.remote.dto

import com.squareup.moshi.Json

/**
 * Odpověď na detail filmu z TMDB API.
 * GET /movie/{movie_id}
 *
 */
data class MovieDto(
    val id: Int,
    val title: String,
    val overview: String?,

    @Json(name = "poster_path")
    val posterPath: String?,

    @Json(name = "release_date")
    val releaseDate: String?,

    val genres: List<GenreDto> = emptyList()
)

/**
 * Žánr v detailu filmu - objekt s ID a jménem.
 * Používá se uvnitř MovieDto.
 */
data class GenreDto(
    val id: Int,
    val name: String
)