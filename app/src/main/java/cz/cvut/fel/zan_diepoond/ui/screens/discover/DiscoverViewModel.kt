package cz.cvut.fel.zan_diepoond.ui.screens.discover

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.repository.MovieRepository
import cz.cvut.fel.zan_diepoond.data.repository.SearchResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Discover obrazovku.
 */
data class DiscoverUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel pro Discover obrazovku.
 *
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DiscoverViewModel(
    private val repository: MovieRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val queryFlow: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val resultsFlow: StateFlow<List<SearchResult>> = queryFlow
        .debounce(500)
        .flatMapLatest { query ->
            flow {
                if (query.length < 2) {
                    emit(emptyList())
                    return@flow
                }
                _isLoading.value = true
                _errorMessage.value = null
                repository.searchMovies(query)
                    .onSuccess { emit(it) }
                    .onFailure {
                        _errorMessage.value = it.message ?: "Unknown error"
                        emit(emptyList())
                    }
                _isLoading.value = false
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<DiscoverUiState> = kotlinx.coroutines.flow.combine(
        queryFlow,
        resultsFlow,
        _isLoading.asStateFlow(),
        _errorMessage.asStateFlow()
    ) { query, results, loading, error ->
        DiscoverUiState(
            query = query,
            results = results,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoverUiState()
    )

    // ==========================================
    // UI ACTIONS
    // ==========================================

    fun setQuery(query: String) {
        savedStateHandle[QUERY_KEY] = query
    }

    fun addToWatchlist(result: SearchResult) {
        viewModelScope.launch {
            repository.addToWatchlist(
                movie = result.movie,
                genreIds = result.genreIds
            )
        }
    }

    companion object {
        private const val QUERY_KEY = "discover_query"

        fun provideFactory(repository: MovieRepository) = viewModelFactory {
            initializer {
                DiscoverViewModel(
                    repository = repository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}