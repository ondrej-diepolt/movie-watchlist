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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.cvut.fel.zan_diepoond.ui.theme.MovieWatchlistTheme

/**
 * Komponenta pro zobrazení posteru filmu.
 *
 * @param posterPath relativní cesta k posteru,
 *                   null pokud film nemá poster
 * @param contentDescription text pro accessibility (screenreader)
 * @param modifier Compose modifier pro úpravu velikosti, paddingu atd.
 */
@Composable
fun PosterImage(
    posterPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        //Placehoolder ICON
        Icon(
            imageVector = Icons.Default.Movie,
            contentDescription = contentDescription,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PosterImagePreview() {
    MovieWatchlistTheme {
        PosterImage(
            posterPath = null,
            contentDescription = "Movie poster",
            modifier = Modifier.size(80.dp, 120.dp)
        )
    }
}