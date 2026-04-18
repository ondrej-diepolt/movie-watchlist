package cz.cvut.fel.zan_diepoond.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

/**
 * Relation class kombinující film, jeho žánry a watchlist záznam.
 *
 * @property movie základní data filmu (@Embedded - property jsou
 *                 přímo v tomto Relation objektu)
 * @property genres seznam žánrů filmu, získaných přes junction tabulku
 * @property watchlistEntry watchlist záznam, pokud existuje (nullable).
 *                          Jeden film má max. jeden záznam (unique index v DB).
 */
data class MovieWithGenresAndEntry(
    @Embedded val movie: MovieEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = MovieGenreCrossRef::class,
            parentColumn = "movieId",
            entityColumn = "genreId"
        )
    )
    val genres: List<GenreEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "movieId"
    )
    val watchlistEntry: WatchlistEntryEntity?
)