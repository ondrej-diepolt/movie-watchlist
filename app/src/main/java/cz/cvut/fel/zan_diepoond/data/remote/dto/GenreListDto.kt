package cz.cvut.fel.zan_diepoond.data.remote.dto

/**
 * Odpověď na seznam všech filmových žánrů.
 * GET /genre/movie/list
 *
 */
data class GenreListDto(
    val genres: List<GenreDto>
)