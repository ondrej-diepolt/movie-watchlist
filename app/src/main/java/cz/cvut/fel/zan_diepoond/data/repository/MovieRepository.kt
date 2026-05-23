package cz.cvut.fel.zan_diepoond.data.repository

import cz.cvut.fel.zan_diepoond.data.local.dao.GenreDao
import cz.cvut.fel.zan_diepoond.data.local.dao.MovieDao
import cz.cvut.fel.zan_diepoond.data.local.dao.WatchlistDao
import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchlistEntryEntity
import cz.cvut.fel.zan_diepoond.data.remote.TmdbApi
import cz.cvut.fel.zan_diepoond.data.remote.toGenreEntity
import cz.cvut.fel.zan_diepoond.data.remote.toMovieEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map

/**
 * Repository pro filmy, watchlist a žánry.
 *
 * Kombinuje:
 * - Lokální Room DB
 * - TMDB REST API
 *
 * Read operace vrací Flow (reactive, auto-update).
 * Write operace jsou suspend a běží na Dispatchers.IO.
 * Síťové operace vrací Result<T> pro explicit error handling.
 */
class MovieRepository(
    private val movieDao: MovieDao,
    private val watchlistDao: WatchlistDao,
    private val genreDao: GenreDao,
    private val tmdbApi: TmdbApi
) {

    // ==========================================
    // READ OPERATIONS (Flow - reactive)
    // ==========================================

    fun observeWatchlist(): Flow<List<MovieWithGenresAndEntry>> =
        watchlistDao.observeAllWatchlisted()

    fun observeWatchlistByStatus(status: WatchStatus): Flow<List<MovieWithGenresAndEntry>> =
        watchlistDao.observeByStatus(status)

    fun observeMovie(movieId: Int): Flow<MovieWithGenresAndEntry?> =
        movieDao.observeMovie(movieId)

    fun observeTotalCount(): Flow<Int> =
        watchlistDao.observeTotalCount()

    fun observeCountByStatus(status: WatchStatus): Flow<Int> =
        watchlistDao.observeCountByStatus(status)

    fun observeAllGenres(): Flow<List<GenreEntity>> =
        genreDao.observeAll()

    fun observeWatchlistedIds(): Flow<Set<Int>> =
        watchlistDao.observeAllWatchlisted()
            .map { items -> items.map { it.movie.id }.toSet() }

    /**
     * Jednorázové (ne-reaktivní) načtení filmu z lokální DB.
     * Vrací null, pokud film v DB ještě není.
     *
     * Používá MovieDetailViewModel k rozhodnutí, jestli je potřeba
     * detail dotáhnout ze sítě.
     */
    suspend fun getMovieOnce(movieId: Int): MovieWithGenresAndEntry? =
        withContext(Dispatchers.IO) {
            movieDao.getMovie(movieId)
        }

    // ==========================================
    // LOCAL WRITE OPERATIONS
    // ==========================================

    suspend fun addToWatchlist(
        movie: MovieEntity,
        genreIds: List<Int>,
        status: WatchStatus = WatchStatus.WANT_TO_WATCH
    ) = withContext(Dispatchers.IO) {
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

    suspend fun removeFromWatchlist(movieId: Int) = withContext(Dispatchers.IO) {
        watchlistDao.deleteEntryForMovie(movieId)
    }

    suspend fun updateStatus(movieId: Int, status: WatchStatus) = withContext(Dispatchers.IO) {
        val entry = watchlistDao.getEntryForMovie(movieId) ?: return@withContext
        watchlistDao.upsertEntry(entry.copy(status = status))
    }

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

    suspend fun hasGenres(): Boolean = withContext(Dispatchers.IO) {
        genreDao.count() > 0
    }

    suspend fun insertGenres(genres: List<GenreEntity>) = withContext(Dispatchers.IO) {
        genreDao.upsertAll(genres)
    }

    // ==========================================
    // TMDB NETWORK OPERATIONS
    // ==========================================

    /**
     * Vyhledá filmy podle textového dotazu přes TMDB API.
     *
     * Vrací Result<List<SearchResult>> - success s výsledky, nebo failure s chybou.
     * Výsledky ukládány až při addToWatchlist.
     */
    suspend fun searchMovies(query: String): Result<List<SearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = tmdbApi.searchMovies(query = query)
                response.results.map { dto ->
                    SearchResult(
                        movie = dto.toMovieEntity(),
                        genreIds = dto.genreIds
                    )
                }
            }
        }

    /**
     * Načte detail filmu z TMDB a uloží jej do lokální DB.
     *
     * Detail endpoint vrací žánry jako plné objekty {id, name}, takže je
     * uložíme do tabulky genres DŘÍV než vazby v movie_genre. Jinak by
     * selhal foreign key constraint (movie_genre.genreId -> genres.id) -
     * třeba když se aplikace spustila bez sítě a bootstrap žánrů selhal.
     */
    suspend fun fetchAndStoreMovie(movieId: Int): Result<MovieEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dto = tmdbApi.getMovieDetail(movieId)

                genreDao.upsertAll(dto.genres.map { it.toGenreEntity() })

                val entity = dto.toMovieEntity()
                val genreIds = dto.genres.map { it.id }
                movieDao.upsertMovieWithGenres(entity, genreIds)
                entity
            }
        }

    /**
     * Stáhne seznam všech žánrů z TMDB a uloží do lokální DB.
     */
    suspend fun refreshGenres(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = tmdbApi.getGenres()
            val entities = response.genres.map { it.toGenreEntity() }
            genreDao.upsertAll(entities)
            Unit
        }
    }
}

/**
 * Výsledek vyhledávání - kombinuje film a ID jeho žánrů.
 */
data class SearchResult(
    val movie: MovieEntity,
    val genreIds: List<Int>
)