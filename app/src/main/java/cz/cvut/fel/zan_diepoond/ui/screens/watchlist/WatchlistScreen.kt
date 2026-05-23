package cz.cvut.fel.zan_diepoond.ui.screens.watchlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import cz.cvut.fel.zan_diepoond.R
import cz.cvut.fel.zan_diepoond.MovieWatchlistApp
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieWithGenresAndEntry
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.ui.components.MovieCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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

    // Back tlačítko ukončí selection mode místo navigace zpět
    BackHandler(enabled = uiState.isSelectionMode) {
        viewModel.clearSelection()
    }

    // State pro potvrzovací dialog
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (uiState.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = uiState.selectedIds.size,
                    onCancel = viewModel::clearSelection,
                    onDelete = { showDeleteDialog = true }
                )
            } else {
                TopAppBar(title = { Text(stringResource(R.string.tab_watchlist)) })
            }
        }
    ) { innerPadding ->
        WatchlistContent(
            uiState = uiState,
            onFilterChange = viewModel::setFilter,
            onSearchChange = viewModel::setSearchQuery,
            onMovieClick = { movieId ->
                if (uiState.isSelectionMode) {
                    viewModel.toggleSelection(movieId)
                } else {
                    onMovieClick(movieId)
                }
            },
            onMovieLongClick = viewModel::toggleSelection,
            contentPadding = innerPadding
        )
    }

    // Potvrzovací dialog pro bulk delete
    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            count = uiState.selectedIds.size,
            onConfirm = {
                viewModel.deleteSelected()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

/**
 * Kontextová TopAppBar v selection modu.
 * Zobrazuje počet vybraných filmů a akce.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionTopBar(
    selectedCount: Int,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    TopAppBar(
        title = { Text(stringResource(R.string.selection_count, selectedCount)) },
        navigationIcon = {
            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_cancel_selection)
                )
            }
        },
        actions = {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.cd_delete_selected)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    )
}

/**
 * AlertDialog pro potvrzení hromadného smazání.
 */
@Composable
private fun DeleteConfirmationDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_remove_title)) },
        text = {
            Text(pluralStringResource(R.plurals.dialog_remove_message, count, count))
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_remove))
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WatchlistContent(
    uiState: WatchlistUiState,
    onFilterChange: (WatchStatus?) -> Unit,
    onSearchChange: (String) -> Unit,
    onMovieClick: (Int) -> Unit,
    onMovieLongClick: (Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text(stringResource(R.string.watchlist_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        FilterChipsRow(
            activeFilter = uiState.activeFilter,
            onFilterChange = onFilterChange
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.movies.isEmpty() -> EmptyState(
                    hasFilter = uiState.activeFilter != null,
                    hasSearch = uiState.searchQuery.isNotBlank()
                )
                else -> MovieList(
                    movies = uiState.movies,
                    selectedIds = uiState.selectedIds,
                    isSelectionMode = uiState.isSelectionMode,
                    onMovieClick = onMovieClick,
                    onMovieLongClick = onMovieLongClick
                )
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    activeFilter: WatchStatus?,
    onFilterChange: (WatchStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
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
                label = { Text(stringResource(R.string.watchlist_filter_all)) }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WANT_TO_WATCH,
                onClick = { onFilterChange(WatchStatus.WANT_TO_WATCH) },
                label = { Text(stringResource(R.string.watchlist_filter_want_to_watch)) }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WATCHING,
                onClick = { onFilterChange(WatchStatus.WATCHING) },
                label = { Text(stringResource(R.string.watchlist_filter_watching)) }
            )
        }
        item {
            FilterChip(
                selected = activeFilter == WatchStatus.WATCHED,
                onClick = { onFilterChange(WatchStatus.WATCHED) },
                label = { Text(stringResource(R.string.watchlist_filter_watched)) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MovieList(
    movies: List<MovieWithGenresAndEntry>,
    selectedIds: Set<Int>,
    isSelectionMode: Boolean,
    onMovieClick: (Int) -> Unit,
    onMovieLongClick: (Int) -> Unit,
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
            val movieId = item.movie.id
            MovieCard(
                title = item.movie.title,
                year = item.movie.year,
                posterPath = item.movie.posterPath,
                rating = item.watchlistEntry?.starRating ?: 0,
                status = item.watchlistEntry?.status,
                onClick = { onMovieClick(movieId) },
                isSelected = movieId in selectedIds,
                isSelectionMode = isSelectionMode,
                modifier = Modifier.combinedClickable(
                    onClick = { onMovieClick(movieId) },
                    onLongClick = { onMovieLongClick(movieId) }
                )
            )
        }
    }
}

@Composable
private fun EmptyState(
    hasFilter: Boolean,
    hasSearch: Boolean,
    modifier: Modifier = Modifier
) {
    val message = when {
        hasSearch -> stringResource(R.string.watchlist_empty_search)
        hasFilter -> stringResource(R.string.watchlist_empty_category)
        else -> stringResource(R.string.watchlist_empty_default)
    }

    Text(
        text = message,
        modifier = modifier.padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}