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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Movie Detail obrazovku.
 *
 * @property movie data filmu + žánry + watchlist entry (null = není v DB)
 * @property isInWatchlist zda film je ve watchlistu uživatele
 * @property isLoading zda se data stále načítají (z DB nebo ze sítě)
 * @property errorMessage chyba síťového dotahu (jen pokud nemáme co zobrazit)
 */
data class MovieDetailUiState(
    val movie: MovieWithGenresAndEntry? = null,
    val isInWatchlist: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

/**
 * ViewModel pro detail filmu.
 *
 * Zdroj pravdy je lokální DB (observeMovie). Pokud ale film v DB ještě
 * není - typicky když uživatel otevře detail z Discoveru, aniž by film
 * přidal do watchlistu - ViewModel si jeho detail sám dotáhne z TMDB
 * a uloží do DB. Tím je detail soběstačný a neukáže "Movie not found".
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

    /**
     * Probíhá síťový dotah detailu?
     *
     * Inicializováno na true - dokud v init bloku neověříme DB, považujeme
     * obrazovku za "loading". Tím se vyhneme bliknutí "not found" mezi
     * první emisí prázdné DB a startem síťového dotahu.
     */
    private val _isFetching = MutableStateFlow(true)

    /** Chyba síťového dotahu (null = bez chyby). */
    private val _fetchError = MutableStateFlow<String?>(null)

    /**
     * Reactive UI state - kombinuje tři zdroje:
     * - observeMovie(): film z lokální DB (auto-update při editaci)
     * - _isFetching: probíhá síťový dotah
     * - _fetchError: chyba síťového dotahu
     *
     * Jakmile fetchAndStoreMovie uloží film do DB, observeMovie znovu
     * emituje a UI se automaticky přepne z loadingu na obsah.
     */
    val uiState: StateFlow<MovieDetailUiState> = combine(
        repository.observeMovie(movieId),
        _isFetching,
        _fetchError
    ) { movieFromDb, isFetching, fetchError ->
        MovieDetailUiState(
            movie = movieFromDb,
            isInWatchlist = movieFromDb?.watchlistEntry != null,
            // Loading jen dokud film není v DB a zároveň probíhá dotah.
            isLoading = movieFromDb == null && isFetching,
            // Chybu ukazujeme jen pokud opravdu nemáme co zobrazit.
            errorMessage = if (movieFromDb == null) fetchError else null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MovieDetailUiState()
    )

    init {
        ensureMovieLoaded()
    }

    /**
     * Při otevření obrazovky ověří, zda film je v lokální DB.
     * Pokud ano, jen vypne loading. Pokud ne, dotáhne detail z TMDB.
     */
    private fun ensureMovieLoaded() {
        viewModelScope.launch {
            val existing = repository.getMovieOnce(movieId)
            if (existing == null) {
                fetchDetail()
            } else {
                _isFetching.value = false
            }
        }
    }

    /** Opakování síťového dotahu po chybě (tlačítko Retry). */
    fun retry() {
        viewModelScope.launch { fetchDetail() }
    }

    private suspend fun fetchDetail() {
        _isFetching.value = true
        _fetchError.value = null
        repository.fetchAndStoreMovie(movieId)
            .onFailure { _fetchError.value = it.message ?: "Unknown error" }
        _isFetching.value = false
    }

    // ==========================================
    // UI ACTIONS
    // ==========================================

    /** Aktualizuje status sledování. */
    fun updateStatus(status: WatchStatus) {
        viewModelScope.launch {
            repository.updateStatus(movieId, status)
        }
    }

    /** Aktualizuje hodnocení a recenzi. */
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