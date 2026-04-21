package cz.cvut.fel.zan_diepoond.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository
import cz.cvut.fel.zan_diepoond.ui.navigation.Destinations
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Movie Detail obrazovku.
 *
 * @property movie data filmu + žánry + watchlist entry (null = ještě načítá)
 * @property isInWatchlist zda film je ve watchlistu uživatele
 * @property isLoading zda se data stále načítají
 */
data class MovieDetailUiState(
    val movie: MovieWithGenresAndEntry? = null,
    val isInWatchlist: Boolean = false,
    val isLoading: Boolean = true
)

/**
 * ViewModel pro detail filmu.
 *
 * - Pozoruje film z DB (Flow emituje, když uživatel upraví cokoli)
 * - Exposes actions pro update ratingu/review/statusu
 * - Bulk remove z watchlistu
 *
 * MovieId přichází z navigation argumentu přes SavedStateHandle.
 */
class MovieDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MovieRepository
) : ViewModel() {

    /** ID filmu z navigation argumentu. */
    private val movieId: Int = checkNotNull(savedStateHandle[Destinations.MOVIE_ID_ARG]) {
        "movieId argument is required for MovieDetailScreen"
    }

    /** Reactive UI state - kdykoli se změní film v DB, state se aktualizuje. */
    val uiState: StateFlow<MovieDetailUiState> = repository
        .observeMovie(movieId)
        .map { movieWithDetails ->
            MovieDetailUiState(
                movie = movieWithDetails,
                isInWatchlist = movieWithDetails?.watchlistEntry != null,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MovieDetailUiState()
        )

    // ==========================================
    // UI ACTIONS
    // ==========================================

    /** Aktualizuje status sledování. */
    fun updateStatus(status: WatchStatus) {
        viewModelScope.launch {
            repository.updateStatus(movieId, status)
        }
    }

    /** Aktualizuje hodnocení a recenzi*/
    fun updateRatingAndReview(starRating: Int, textReview: String) {
        viewModelScope.launch {
            repository.updateRatingAndReview(
                movieId = movieId,
                starRating = starRating,
                textReview = textReview
            )
        }
    }

    /** Odebere film z watchlistu. */
    fun removeFromWatchlist() {
        viewModelScope.launch {
            repository.removeFromWatchlist(movieId)
        }
    }

    companion object {
        fun provideFactory(repository: MovieRepository) = viewModelFactory {
            initializer {
                MovieDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = repository
                )
            }
        }
    }
}