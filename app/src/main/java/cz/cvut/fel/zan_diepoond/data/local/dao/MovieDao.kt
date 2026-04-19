package cz.cvut.fel.zan_diepoond.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieGenreCrossRef
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import kotlinx.coroutines.flow.Flow

/**
 * DAO pro operace s tabulkou movies a její M:N vazbu na genres.
 */
@Dao
interface MovieDao {

    /** Vloží film. Pokud už existuje se stejným id, přepíše ho. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovie(movie: MovieEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovies(movies: List<MovieEntity>): List<Long>

    /** Vloží vazby film-žánr. Použít po upsertMovie + po naplnění genres. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovieGenres(refs: List<MovieGenreCrossRef>): List<Long>

    /** Smaže všechny vazby konkrétního filmu (při aktualizaci žánrů). */
    @Query("DELETE FROM movie_genre WHERE movieId = :movieId")
    suspend fun clearGenresForMovie(movieId: Int): Int

    /**
     * Atomicky aktualizuje film a jeho žánry.
     *
     * @Transaction zajistí, že všechny 3 operace proběhnou jako jeden celek.
     * Pokud by selhala jedna, databáze zůstane v původním stavu.
     */
    @Transaction
    suspend fun upsertMovieWithGenres(movie: MovieEntity, genreIds: List<Int>): Long {
        val rowId = upsertMovie(movie)
        clearGenresForMovie(movie.id)
        upsertMovieGenres(genreIds.map { MovieGenreCrossRef(movie.id, it) })
        return rowId
    }

    /**
     * Observovatelný film + žánry + watchlist entry.
     * Flow automaticky emituje novou hodnotu při každé změně v DB.
     *
     * @Transaction nutný u Relation class dotazů - zabrání race condition
     * mezi sub-query pro movie, genres a watchlist entry.
     */
    @Transaction
    @Query("SELECT * FROM movies WHERE id = :id")
    fun observeMovie(id: Int): Flow<MovieWithGenresAndEntry?>

    /** Jednorázové načtení - ekvivalent observeMovie ale bez Flow. */
    @Transaction
    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovie(id: Int): MovieWithGenresAndEntry?

    @Query("DELETE FROM movies WHERE id = :id")
    suspend fun deleteMovie(id: Int): Int
}