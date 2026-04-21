package cz.cvut.fel.zan_diepoond.ui.screens.watchlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan_diepoond.MovieWatchlistApp
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.ui.components.MovieCard

/**
 * Watchlist obrazovka - hlavní obrazovka aplikace.
 *
 * Zobrazuje filmy uživatele filtrované podle stavu sledování s možností
 * textového vyhledávání. Filter a search query přežijí rotaci obrazovky
 * díky SavedStateHandle ve ViewModelu.
 *
 * @param onMovieClick callback při kliku na kartu filmu (navigace na detail)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as MovieWatchlistApp

    val viewModel: WatchlistViewModel = viewModel(
        factory = WatchlistViewModel.provideFactory(app.container.movieRepository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text("Watchlist") })
        }
    ) { innerPadding ->
        WatchlistContent(
            uiState = uiState,
            onFilterChange = viewModel::setFilter,
            onSearchChange = viewModel::setSearchQuery,
            onMovieClick = onMovieClick,
            contentPadding = innerPadding
        )
    }
}

/**
 * Stateless content
 */
@Composable
private fun WatchlistContent(
    uiState: WatchlistUiState,
    onFilterChange: (WatchStatus?) -> Unit,
    onSearchChange: (String) -> Unit,
    onMovieClick: (Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // Search bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search movies...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true
        )

        // Filter chips
        FilterChipsRow(
            activeFilter = uiState.activeFilter,
            onFilterChange = onFilterChange
        )

        // List content
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }
                uiState.movies.isEmpty() -> {
                    EmptyState(
                        hasFilter = uiState.activeFilter != null,
                        hasSearch = uiState.searchQuery.isNotBlank()
                    )
                }
                else -> {
                    MovieList(
                        movies = uiState.movies,
                        onMovieClick = onMovieClick
                    )
                }
            }
        }
    }
}

/**
 * Řádek filter chips - All, Want to watch, Watching, Watched.
 */
@Composable
private fun FilterChipsRow(
    activeFilter: WatchStatus?,
    onFilterChange: (WatchStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Horizontální scrollable row pro úzké obrazovky
    androidx.compose.foundation.lazy.LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            FilterChip(
                selected = activeFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text("All") }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WANT_TO_WATCH,
                onClick = { onFilterChange(WatchStatus.WANT_TO_WATCH) },
                label = { Text("Want to watch") }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WATCHING,
                onClick = { onFilterChange(WatchStatus.WATCHING) },
                label = { Text("Watching") }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WATCHED,
                onClick = { onFilterChange(WatchStatus.WATCHED) },
                label = { Text("Watched") }
            )
        }
    }
}

/**
 * Seznam filmů v LazyColumn.
 */
@Composable
private fun MovieList(
    movies: List<MovieWithGenresAndEntry>,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = movies,
            key = { it.movie.id }
        ) { item ->
            MovieCard(
                title = item.movie.title,
                year = item.movie.year,
                posterPath = item.movie.posterPath,
                rating = item.watchlistEntry?.starRating ?: 0,
                onClick = { onMovieClick(item.movie.id) }
            )
        }
    }
}

/**
 * Prázdný stav se zprávou.
 */
@Composable
private fun EmptyState(
    hasFilter: Boolean,
    hasSearch: Boolean,
    modifier: Modifier = Modifier
) {
    val message = when {
        hasSearch -> "No movies match your search"
        hasFilter -> "No movies in this category"
        else -> "Your watchlist is empty.\nAdd movies from Home screen."
    }

    Text(
        text = message,
        modifier = modifier.padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}