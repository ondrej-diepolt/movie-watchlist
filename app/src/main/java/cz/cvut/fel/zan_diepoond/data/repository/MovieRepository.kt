package cz.cvut.fel.zan_diepoond.data.repository

import cz.cvut.fel.zan_diepoond.data.local.dao.GenreDao
import cz.cvut.fel.zan_diepoond.data.local.dao.MovieDao
import cz.cvut.fel.zan_diepoond.data.local.dao.WatchlistDao
import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchlistEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository pro práci s filmy, watchlistem a žánry.
 */
class MovieRepository(
    private val movieDao: MovieDao,
    private val watchlistDao: WatchlistDao,
    private val genreDao: GenreDao
) {

    // ==========================================
    // ČTECÍ OPERACE
    // ==========================================

    /** Všechny filmy ve watchlistu, řazené od nejnověji přidaného. */
    fun observeWatchlist(): Flow<List<MovieWithGenresAndEntry>> =
        watchlistDao.observeAllWatchlisted()

    /** Filmy ve watchlistu s daným statusem. */
    fun observeWatchlistByStatus(status: WatchStatus): Flow<List<MovieWithGenresAndEntry>> =
        watchlistDao.observeByStatus(status)

    /** Detail filmu podle ID. Emituje null, pokud film v DB není. */
    fun observeMovie(movieId: Int): Flow<MovieWithGenresAndEntry?> =
        movieDao.observeMovie(movieId)

    /** Celkový počet filmů ve watchlistu - pro Home obrazovku. */
    fun observeTotalCount(): Flow<Int> =
        watchlistDao.observeTotalCount()

    /** Počet filmů s daným statusem - pro Home obrazovku. */
    fun observeCountByStatus(status: WatchStatus): Flow<Int> =
        watchlistDao.observeCountByStatus(status)

    /** Všechny žánry seřazené abecedně. */
    fun observeAllGenres(): Flow<List<GenreEntity>> =
        genreDao.observeAll()

    // ==========================================
    // ZÁPISOVÉ OPERACE
    // ==========================================

    /**
     * Přidá film do watchlistu.
     *
     * Pokud už ve watchlistu je, aktualizuje jeho status a ponechá
     * existující rating + review (neztratí uživatelská data).
     */
    suspend fun addToWatchlist(
        movie: MovieEntity,
        genreIds: List<Int>,
        status: WatchStatus = WatchStatus.WANT_TO_WATCH
    ) = withContext(Dispatchers.IO) {
        // Zajistí existenci filmu v DB (upsert)
        movieDao.upsertMovieWithGenres(movie, genreIds)

        val existingEntry = watchlistDao.getEntryForMovie(movie.id)
        val entry = existingEntry?.copy(status = status)
            ?: WatchlistEntryEntity(
                movieId = movie.id,
                status = status,
                starRating = 0,
                textReview = "",
                addedAt = System.currentTimeMillis()
            )

        watchlistDao.upsertEntry(entry)
    }

    /** Odebere film z watchlistu (sám film v DB zůstane). */
    suspend fun removeFromWatchlist(movieId: Int) = withContext(Dispatchers.IO) {
        watchlistDao.deleteEntryForMovie(movieId)
    }

    /** Aktualizuje status sledování. */
    suspend fun updateStatus(movieId: Int, status: WatchStatus) = withContext(Dispatchers.IO) {
        val entry = watchlistDao.getEntryForMovie(movieId) ?: return@withContext
        watchlistDao.upsertEntry(entry.copy(status = status))
    }

    /** Aktualizuje hodnocení*/
    suspend fun updateRatingAndReview(
        movieId: Int,
        starRating: Int,
        textReview: String
    ) = withContext(Dispatchers.IO) {
        val entry = watchlistDao.getEntryForMovie(movieId) ?: return@withContext
        watchlistDao.upsertEntry(
            entry.copy(
                starRating = starRating.coerceIn(0, 5),
                textReview = textReview
            )
        )
    }

    /** Ověří, zda jsou v DB předplněné žánry */
    suspend fun hasGenres(): Boolean = withContext(Dispatchers.IO) {
        genreDao.count() > 0
    }

    /** Bulk insert žánrů - použije se při první inicializaci z TMDB. */
    suspend fun insertGenres(genres: List<GenreEntity>) = withContext(Dispatchers.IO) {
        genreDao.upsertAll(genres)
    }
}