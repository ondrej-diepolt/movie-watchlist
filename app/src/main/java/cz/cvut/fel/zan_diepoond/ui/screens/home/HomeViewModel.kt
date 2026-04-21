package cz.cvut.fel.zan_diepoond.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Home obrazovku.
 *
 * @property totalCount celkový počet filmů ve watchlistu
 * @property wantToWatchCount počet filmů se statusem WANT_TO_WATCH
 * @property watchingCount počet filmů se statusem WATCHING
 * @property watchedCount počet filmů se statusem WATCHED
 */
data class HomeUiState(
    val totalCount: Int = 0,
    val wantToWatchCount: Int = 0,
    val watchingCount: Int = 0,
    val watchedCount: Int = 0
)

/**
 * ViewModel pro Home obrazovku.
 *
 */
class HomeViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    /**
     * Reactive UI state - kombinuje počty z Repository.
     * Automaticky se aktualizuje při jakékoliv změně ve watchlistu.
     */
    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeTotalCount(),
        repository.observeCountByStatus(WatchStatus.WANT_TO_WATCH),
        repository.observeCountByStatus(WatchStatus.WATCHING),
        repository.observeCountByStatus(WatchStatus.WATCHED)
    ) { total, wantToWatch, watching, watched ->
        HomeUiState(
            totalCount = total,
            wantToWatchCount = wantToWatch,
            watchingCount = watching,
            watchedCount = watched
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    /**
     * Testovací funkce: přidá film do watchlistu.
     *
     */
    fun addSampleMovie() {
        viewModelScope.launch {
            val sampleMovie = MovieEntity(
                id = (1000..9999).random(),
                title = listOf("Inception", "The Matrix", "Interstellar", "Dune", "Arrival")
                    .random(),
                year = (1990..2024).random(),
                overview = "Sample movie for testing data pipeline.",
                posterPath = null
            )
            repository.addToWatchlist(
                movie = sampleMovie,
                genreIds = emptyList(),
                status = listOf(
                    WatchStatus.WANT_TO_WATCH,
                    WatchStatus.WATCHING,
                    WatchStatus.WATCHED
                ).random()
            )
        }
    }

    companion object {
        /**
         * Factory pro vytvoření HomeViewModel s Repository dependency.
         * Používá se v HomeScreen přes viewModel(factory = ...).
         */
        fun provideFactory(repository: MovieRepository) = viewModelFactory {
            initializer {
                HomeViewModel(repository)
            }
        }
    }
}