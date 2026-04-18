package cz.cvut.fel.zan_diepoond.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entita filmového žánru.
 *
 * Žánry se předplňují při prvním spuštění aplikace z TMDB endpointu
 * ID je TMDB genre ID
 *
 * @property id TMDB genre ID, primární klíč
 * @property name Název žánru (lokalizovaný - "Action", "Sci-Fi", atd.)
 */
@Entity(tableName = "genres")
data class GenreEntity(
    @PrimaryKey val id: Int,
    val name: String
)