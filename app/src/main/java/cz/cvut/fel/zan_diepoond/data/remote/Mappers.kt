package cz.cvut.fel.zan_diepoond.data.remote

import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.remote.dto.GenreDto
import cz.cvut.fel.zan_diepoond.data.remote.dto.MovieDto
import cz.cvut.fel.zan_diepoond.data.remote.dto.SearchResultDto

/**
 * Mapper funkce pro konverzi DTO (síťové) → Entity (databázové).
 *
 * Extension functions umožňují čistý volání: dto.toEntity() místo toEntity(dto).
 */

/** MovieDto (detail endpoint) → MovieEntity */
fun MovieDto.toMovieEntity(): MovieEntity = MovieEntity(
    id = this.id,
    title = this.title,
    year = extractYear(this.releaseDate),
    overview = this.overview.orEmpty(),
    posterPath = this.posterPath
)

fun SearchResultDto.toMovieEntity(): MovieEntity = MovieEntity(
    id = this.id,
    title = this.title,
    year = extractYear(this.releaseDate),
    overview = this.overview.orEmpty(),
    posterPath = this.posterPath
)


fun GenreDto.toGenreEntity(): GenreEntity = GenreEntity(
    id = this.id,
    name = this.name
)

/**
 * Extrahuje rok z TMDB release_date ("2010-07-16" → 2010).
 * Vrátí 0, pokud je datum prázdné, null nebo ve špatném formátu.
 */
private fun extractYear(releaseDate: String?): Int {
    if (releaseDate.isNullOrBlank()) return 0
    return releaseDate.take(4).toIntOrNull() ?: 0
}