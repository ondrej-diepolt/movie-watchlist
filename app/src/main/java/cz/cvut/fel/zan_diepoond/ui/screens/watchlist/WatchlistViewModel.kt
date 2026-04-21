package cz.cvut.fel.zan_diepoond.ui.screens.watchlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Watchlist obrazovku.
 *
 * @property movies aktuálně zobrazený seznam filmů (po filtru + search)
 * @property activeFilter zvolený stav sledování (null = All)
 * @property searchQuery aktuální vyhledávaný text
 * @property isLoading zda se data načítají (initial load)
 */
data class WatchlistUiState(
    val movies: List<MovieWithGenresAndEntry> = emptyList(),
    val activeFilter: WatchStatus? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true
)

/**
 * ViewModel pro Watchlist obrazovku.
 *
 * Funkce:
 * - Zobrazuje seznam filmů ve watchlistu
 * - Filtrování podle WatchStatus (null = zobrazit vše)
 * - Textové vyhledávání v názvech filmů (client-side)
 * - Stav filtru a searche přežije rotaci přes SavedStateHandle
 *
 * Used keys in SavedStateHandle:
 * - FILTER_KEY: String? (WatchStatus.name nebo null)
 * - SEARCH_KEY: String
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModel(
    private val repository: MovieRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    /** Flow filtru - null znamená "zobrazit vše". */
    private val filterFlow: StateFlow<WatchStatus?> = savedStateHandle
        .getStateFlow(FILTER_KEY, null as String?)
        .map { statusName -> statusName?.let { WatchStatus.valueOf(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    /** Flow vyhledávacího textu. */
    private val searchFlow: StateFlow<String> = savedStateHandle
        .getStateFlow(SEARCH_KEY, "")

    /**
     * Kombinuje filtr + search + Room Flow do výsledného UiState.
     *
     * flatMapLatest: když se změní filter, přepneme na jiný Room Flow.
     * combine uvnitř: kombinuje movies + searchQuery do finálního seznamu.
     */
    val uiState: StateFlow<WatchlistUiState> = filterFlow
        .flatMapLatest { currentFilter ->
            val moviesFlow: Flow<List<MovieWithGenresAndEntry>> = if (currentFilter == null) {
                repository.observeWatchlist()
            } else {
                repository.observeWatchlistByStatus(currentFilter)
            }

            combine(moviesFlow, searchFlow) { movies, query ->
                val filtered = if (query.isBlank()) {
                    movies
                } else {
                    movies.filter { item ->
                        item.movie.title.contains(query, ignoreCase = true)
                    }
                }
                WatchlistUiState(
                    movies = filtered,
                    activeFilter = currentFilter,
                    searchQuery = query,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WatchlistUiState()
        )

    // ==========================================
    // UI ACTIONS
    // ==========================================

    fun setFilter(status: WatchStatus?) {
        savedStateHandle[FILTER_KEY] = status?.name
    }

    fun setSearchQuery(query: String) {
        savedStateHandle[SEARCH_KEY] = query
    }

    fun removeFromWatchlist(movieId: Int) {
        viewModelScope.launch {
            repository.removeFromWatchlist(movieId)
        }
    }

    companion object {
        private const val FILTER_KEY = "watchlist_filter"
        private const val SEARCH_KEY = "watchlist_search"

        fun provideFactory(repository: MovieRepository) = viewModelFactory {
            initializer {
                WatchlistViewModel(
                    repository = repository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}