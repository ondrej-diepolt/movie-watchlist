package cz.cvut.fel.zan_diepoond.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Uživatelský záznam k filmu ve watchlistu.
 *
 * Jeden film může mít nejvýše jeden WatchlistEntry
 * (uživatel ho buď ve watchlistu má, nebo ne).
 * Unikátnost zajišťuje index na movieId.
 *
 * Cizí klíč na MovieEntity s CASCADE delete:
 * když smažeme film z DB, smaže se i záznam ve watchlistu.
 *
 * @property id interní ID záznamu, auto-generated
 * @property movieId ID filmu, na který se záznam vztahuje (foreign key)
 * @property status stav sledování (WANT_TO_WATCH / WATCHING / WATCHED)
 * @property starRating hodnocení 0-5 hvězd
 * @property textReview textová recenze (může být prázdný String "")
 * @property addedAt timestamp přidání (Unix millis)
 */
@Entity(
    tableName = "watchlist_entries",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["movieId"], unique = true)]
)
data class WatchlistEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val movieId: Int,
    val status: WatchStatus,
    val starRating: Int,
    val textReview: String,
    val addedAt: Long
)