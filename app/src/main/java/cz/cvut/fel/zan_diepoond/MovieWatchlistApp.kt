package cz.cvut.fel.zan_diepoond

import android.app.Application
import android.util.Log
import cz.cvut.fel.zan_diepoond.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class aplikace Movie Watchlist.
 *
 */
class MovieWatchlistApp : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        bootstrapGenres()
    }

    /**
     * Při prvním spuštění načte kompletní seznam žánrů z TMDB.
     * Pokud žánry už v DB jsou, nic nedělá.
     */
    private fun bootstrapGenres() {
        applicationScope.launch {
            try {
                if (!container.movieRepository.hasGenres()) {
                    container.movieRepository.refreshGenres()
                        .onSuccess { Log.i(TAG, "Genres bootstrapped from TMDB") }
                        .onFailure { Log.w(TAG, "Failed to bootstrap genres: ${it.message}") }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bootstrap failed", e)
            }
        }
    }

    companion object {
        private const val TAG = "MovieWatchlistApp"
    }
}