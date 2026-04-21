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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state pro Watchlist obrazovku.
 *
 * @property movies aktuálně zobrazený seznam (po filtru + search)
 * @property activeFilter zvolený stav sledování (null = All)
 * @property searchQuery aktuální vyhledávaný text
 * @property selectedIds IDs filmů aktuálně vybraných v multi-select modu
 * @property isLoading zda se data načítají
 */
data class WatchlistUiState(
    val movies: List<MovieWithGenresAndEntry> = emptyList(),
    val activeFilter: WatchStatus? = null,
    val searchQuery: String = "",
    val selectedIds: Set<Int> = emptySet(),
    val isLoading: Boolean = true
) {
    /** multi-select mod  */
    val isSelectionMode: Boolean get() = selectedIds.isNotEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModel(
    private val repository: MovieRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val filterFlow: StateFlow<WatchStatus?> = savedStateHandle
        .getStateFlow(FILTER_KEY, null as String?)
        .map { statusName -> statusName?.let { WatchStatus.valueOf(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val searchFlow: StateFlow<String> = savedStateHandle
        .getStateFlow(SEARCH_KEY, "")

    /** Multi-select state - po rotaci se výběr zruší. */
    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())
    private val selectedIdsFlow: StateFlow<Set<Int>> = _selectedIds.asStateFlow()

    val uiState: StateFlow<WatchlistUiState> = filterFlow
        .flatMapLatest { currentFilter ->
            val moviesFlow: Flow<List<MovieWithGenresAndEntry>> = if (currentFilter == null) {
                repository.observeWatchlist()
            } else {
                repository.observeWatchlistByStatus(currentFilter)
            }

            combine(moviesFlow, searchFlow, selectedIdsFlow) { movies, query, selected ->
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
                    selectedIds = selected,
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

    /** Toggle výběru filmu (přidá / odebere z selectedIds). */
    fun toggleSelection(movieId: Int) {
        _selectedIds.update { current ->
            if (movieId in current) current - movieId else current + movieId
        }
    }

    /** Opustí multi-select mode, zruší všechny výběry. */
    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    /** Smaže všechny vybrané filmy z watchlistu, opustí mode. */
    fun deleteSelected() {
        viewModelScope.launch {
            val toDelete = _selectedIds.value
            toDelete.forEach { movieId ->
                repository.removeFromWatchlist(movieId)
            }
            _selectedIds.value = emptySet()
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