package cz.cvut.fel.zan_diepoond.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import cz.cvut.fel.zan_diepoond.BuildConfig
import cz.cvut.fel.zan_diepoond.ui.theme.MovieWatchlistTheme

/**
 * Komponenta pro zobrazení posteru filmu.
 *
 * Používá Coil (SubcomposeAsyncImage) pro asynchronní stahování z TMDB:
 *
 * @param posterPath relativní cesta z TMDB
 * @param contentDescription text pro accessibility
 */
@Composable
fun PosterImage(
    posterPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    // Sestaví plnou URL, nebo null pokud poster neexistuje
    val imageUrl = posterPath?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$it" }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl != null) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                loading = { PlaceholderIcon() },
                error = { PlaceholderIcon() }
            )
        } else {
            PlaceholderIcon()
        }
    }
}

/**
 * Placeholder obsah - zobrazí se pokud poster chybí, načítá se nebo selhalo stahování.
 */
@Composable
private fun PlaceholderIcon() {
    Icon(
        imageVector = Icons.Default.Movie,
        contentDescription = null,
        modifier = Modifier.size(32.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun PosterImageNullPreview() {
    MovieWatchlistTheme {
        PosterImage(
            posterPath = null,
            contentDescription = "No poster",
            modifier = Modifier.size(80.dp, 120.dp)
        )
    }
}