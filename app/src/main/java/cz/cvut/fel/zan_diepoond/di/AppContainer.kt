package cz.cvut.fel.zan_diepoond.di

import android.content.Context
import cz.cvut.fel.zan_diepoond.data.local.AppDatabase
import cz.cvut.fel.zan_diepoond.data.preferences.UserPreferencesRepository
import cz.cvut.fel.zan_diepoond.data.remote.TmdbApi
import cz.cvut.fel.zan_diepoond.data.remote.TmdbClientFactory
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository

/**
 * Manuální Dependency Injection container.
 *
 * Drží singletons:
 * - AppDatabase (Room)
 * - TmdbApi (Retrofit klient)
 * - MovieRepository (kombinuje oba)
 * - UserPreferencesRepository (DataStore)
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        AppDatabase.get(appContext)
    }

    private val tmdbApi: TmdbApi by lazy {
        TmdbClientFactory.create()
    }

    val movieRepository: MovieRepository by lazy {
        MovieRepository(
            movieDao = database.movieDao(),
            watchlistDao = database.watchlistDao(),
            genreDao = database.genreDao(),
            tmdbApi = tmdbApi
        )
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }
}