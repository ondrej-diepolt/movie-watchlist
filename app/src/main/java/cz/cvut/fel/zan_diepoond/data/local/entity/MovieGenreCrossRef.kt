package cz.cvut.fel.zan_diepoond.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Junction tabulka realizující M:N vztah mezi filmy a žánry.
 *
 * Složený primární klíč (movieId + genreId) zajišťuje, že stejná
 * kombinace se nemůže objevit dvakrát - film nemůže mít stejný žánr
 * přiřazený dvakrát.
 *
 * Cizí klíče s CASCADE delete: smažeme-li film nebo žánr,
 * automaticky se odstraní i odpovídající vazby v této tabulce.
 *
 * @property movieId ID filmu (cizí klíč na movies.id)
 * @property genreId ID žánru (cizí klíč na genres.id)
 */
@Entity(
    tableName = "movie_genre",
    primaryKeys = ["movieId", "genreId"],
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GenreEntity::class,
            parentColumns = ["id"],
            childColumns = ["genreId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("genreId")]
)
data class MovieGenreCrossRef(
    val movieId: Int,
    val genreId: Int
)