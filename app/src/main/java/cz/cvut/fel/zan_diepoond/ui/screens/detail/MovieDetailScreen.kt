package cz.cvut.fel.zan_diepoond.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import cz.cvut.fel.zan_diepoond.R
import cz.cvut.fel.zan_diepoond.MovieWatchlistApp
import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchlistEntryEntity
import cz.cvut.fel.zan_diepoond.ui.components.PosterImage
import cz.cvut.fel.zan_diepoond.ui.components.StarRating

/**
 * Detail filmu - zobrazení a editace uživatelské recenze.
 *
 * Film se bere z lokální DB. Pokud v DB není (otevřeno z Discoveru),
 * ViewModel ho sám dotáhne z TMDB - viz MovieDetailViewModel.
 *
 * @param onBack callback pro navigaci zpět
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as MovieWatchlistApp

    val viewModel: MovieDetailViewModel = viewModel(
        factory = MovieDetailViewModel.provideFactory(app.container.movieRepository)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.movie?.movie?.title ?: stringResource(R.string.detail_title_fallback)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (uiState.isInWatchlist) {
                        IconButton(onClick = {
                            viewModel.removeFromWatchlist()
                            onBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_remove_from_watchlist)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingState(innerPadding)
            }
            // Film není v DB a síťový dotah selhal -> chyba s možností opakování.
            uiState.movie == null && uiState.errorMessage != null -> {
                ErrorWithRetryState(
                    contentPadding = innerPadding,
                    message = uiState.errorMessage!!,
                    onRetry = viewModel::retry
                )
            }
            uiState.movie == null -> {
                NotFoundState(innerPadding)
            }
            else -> {
                MovieDetailContent(
                    movie = uiState.movie!!.movie,
                    genres = uiState.movie!!.genres,
                    watchlistEntry = uiState.movie!!.watchlistEntry,
                    onStatusChange = viewModel::updateStatus,
                    onSaveJournal = { rating, review ->
                        viewModel.updateRatingAndReview(rating, review)
                        onBack()
                    },
                    contentPadding = innerPadding
                )
            }
        }
    }
}

@Composable
private fun LoadingState(contentPadding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun NotFoundState(contentPadding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.detail_not_found),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/**
 * Chybový stav s tlačítkem Retry - když selhal síťový dotah detailu.
 */
@Composable
private fun ErrorWithRetryState(
    contentPadding: PaddingValues,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = stringResource(R.string.discover_error_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun MovieDetailContent(
    movie: MovieEntity,
    genres: List<GenreEntity>,
    watchlistEntry: WatchlistEntryEntity?,
    onStatusChange: (WatchStatus) -> Unit,
    onSaveJournal: (Int, String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Poster + header info
        Row(verticalAlignment = Alignment.Top) {
            PosterImage(
                posterPath = movie.posterPath,
                contentDescription = stringResource(R.string.cd_poster_for, movie.title),
                modifier = Modifier.size(width = 120.dp, height = 180.dp)
            )

            Spacer(modifier = Modifier.size(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = movie.year.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        genres.take(3).forEach { genre ->
                            AssistChip(
                                onClick = {},
                                label = { Text(genre.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Overview
        if (movie.overview.isNotBlank()) {
            Text(
                text = stringResource(R.string.detail_section_overview),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = movie.overview,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Journal section - jen pokud je film ve watchlistu
        if (watchlistEntry != null) {
            JournalSection(
                entry = watchlistEntry,
                onStatusChange = onStatusChange,
                onSaveJournal = onSaveJournal
            )
        } else {
            Text(
                text = stringResource(R.string.detail_not_in_watchlist),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Sekce "Curator's Journal" - editovatelný rating, status, review.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalSection(
    entry: WatchlistEntryEntity,
    onStatusChange: (WatchStatus) -> Unit,
    onSaveJournal: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Lokální edit state - inicializovaný z DB
    var editedRating by remember(entry.id) { mutableIntStateOf(entry.starRating) }
    var editedReview by remember(entry.id) { mutableStateOf(entry.textReview) }

    var statusExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.detail_section_journal),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Rating
        Text(
            text = stringResource(R.string.detail_label_rating),
            style = MaterialTheme.typography.labelMedium
        )
        StarRating(
            rating = editedRating,
            onRatingChange = { editedRating = it },
            starSize = 32.dp
        )

        // Status dropdown
        Text(
            text = stringResource(R.string.detail_label_status),
            style = MaterialTheme.typography.labelMedium
        )
        ExposedDropdownMenuBox(
            expanded = statusExpanded,
            onExpandedChange = { statusExpanded = !statusExpanded }
        ) {
            OutlinedTextField(
                value = entry.status.displayName(),
                onValueChange = {},
                readOnly = true,
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {
                WatchStatus.entries.forEach { status ->
                    DropdownMenuItem(
                        text = { Text(status.displayName()) },
                        onClick = {
                            onStatusChange(status)
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        // Review text
        Text(
            text = stringResource(R.string.detail_label_review),
            style = MaterialTheme.typography.labelMedium
        )
        OutlinedTextField(
            value = editedReview,
            onValueChange = { editedReview = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text(stringResource(R.string.detail_review_placeholder)) }
        )

        // Save button
        Button(
            onClick = { onSaveJournal(editedRating, editedReview) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.detail_action_update_journal))
        }
    }
}

/** Friendly name pro WatchStatus enum - jako @Composable extension. */
@Composable
private fun WatchStatus.displayName(): String = when (this) {
    WatchStatus.WANT_TO_WATCH -> stringResource(R.string.status_want_to_watch)
    WatchStatus.WATCHING -> stringResource(R.string.status_watching)
    WatchStatus.WATCHED -> stringResource(R.string.status_watched)
}