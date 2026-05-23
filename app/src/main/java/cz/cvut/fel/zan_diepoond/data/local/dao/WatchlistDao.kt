package cz.cvut.fel.zan_diepoond.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchlistEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO pro operace s tabulkou watchlist_entries a agregace s movies.
 */
@Dao
interface WatchlistDao {

    /** Vloží/nahradí watchlist záznam. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: WatchlistEntryEntity): Long

    /** Vrátí watchlist entry konkrétního filmu, nebo null pokud neexistuje. */
    @Query("SELECT * FROM watchlist_entries WHERE movieId = :movieId LIMIT 1")
    suspend fun getEntryForMovie(movieId: Int): WatchlistEntryEntity?

    /** Smaže watchlist entry (film zůstává v DB). */
    @Query("DELETE FROM watchlist_entries WHERE movieId = :movieId")
    suspend fun deleteEntryForMovie(movieId: Int): Int

    /**
     * Všechny filmy ve watchlistu, seřazené od nejnověji přidaného.
     */
    @Transaction
    @Query(
        """
        SELECT m.* FROM movies m
        INNER JOIN watchlist_entries w ON w.movieId = m.id
        ORDER BY m.title COLLATE NOCASE ASC
        """
    )
    fun observeAllWatchlisted(): Flow<List<MovieWithGenresAndEntry>>

    /**
     * Filmy ve watchlistu s daným statusem.
     */
    @Transaction
    @Query(
        """
        SELECT m.* FROM movies m
        INNER JOIN watchlist_entries w ON w.movieId = m.id
        WHERE w.status = :status
        ORDER BY m.title COLLATE NOCASE ASC
        """
    )
    fun observeByStatus(status: WatchStatus): Flow<List<MovieWithGenresAndEntry>>

    /** Celkový počet filmů ve watchlistu - pro Home obrazovku. */
    @Query("SELECT COUNT(*) FROM watchlist_entries")
    fun observeTotalCount(): Flow<Int>

    /** Počet filmů s daným statusem - pro Home obrazovku. */
    @Query("SELECT COUNT(*) FROM watchlist_entries WHERE status = :status")
    fun observeCountByStatus(status: WatchStatus): Flow<Int>
}