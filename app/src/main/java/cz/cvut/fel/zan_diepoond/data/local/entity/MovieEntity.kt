package cz.cvut.fel.zan_diepoond.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entita filmu stažená z TMDB API a uložená lokálně.
 *
 * @property id TMDB ID filmu, primární klíč
 * @property title Název filmu (lokalizovaný dle TMDB jazyka)
 * @property year Rok vydání (0 pokud neznámý - viz release_date v TMDB)
 * @property overview Popis děje
 * @property posterPath Relativní cesta k posteru, prefix viz TMDB_IMAGE_BASE_URL.
 *                     Může být null - ne všechny filmy mají poster.
 */
@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val year: Int,
    val overview: String,
    val posterPath: String?
)