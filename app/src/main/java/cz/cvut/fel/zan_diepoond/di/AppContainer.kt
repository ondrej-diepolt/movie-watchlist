package cz.cvut.fel.zan_diepoond.di

import android.content.Context
import cz.cvut.fel.zan_diepoond.data.local.AppDatabase
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository

/**
 * Dependency Injection container.
 *
 * Drží singletons potřebné pro celou aplikaci:
 * - AppDatabase (Room)
 * - MovieRepository
 *
 * Vytváří se v MovieWatchlistApp.onCreate() a je přístupný
 * přes (context.applicationContext as MovieWatchlistApp).container.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    /**
     * Lazy-initialized Room database.
     * Vytvoří se při prvním přístupu, pak cachována.
     */
    private val database: AppDatabase by lazy {
        AppDatabase.get(appContext)
    }

    /**
     * Lazy-initialized Repository.
     */
    val movieRepository: MovieRepository by lazy {
        MovieRepository(
            movieDao = database.movieDao(),
            watchlistDao = database.watchlistDao(),
            genreDao = database.genreDao()
        )
    }
}