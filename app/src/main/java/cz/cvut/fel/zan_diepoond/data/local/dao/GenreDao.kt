package cz.cvut.fel.zan_diepoond.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO pro tabulku genres.
 *
 * Žánry se načítají z TMDB jednorázově při prvním spuštění
 * a pak už jen čtou.
 */
@Dao
interface GenreDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(genres: List<GenreEntity>): List<Long>

    @Query("SELECT * FROM genres ORDER BY name ASC")
    fun observeAll(): Flow<List<GenreEntity>>

    /** Použito k rozhodnutí, jestli je potřeba žánry stahovat z API. */
    @Query("SELECT COUNT(*) FROM genres")
    suspend fun count(): Int
}