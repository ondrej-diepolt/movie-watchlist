package cz.cvut.fel.zan_diepoond.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.cvut.fel.zan_diepoond.ui.theme.MovieWatchlistTheme
import cz.cvut.fel.zan_diepoond.ui.theme.StarYellow
import androidx.compose.ui.res.stringResource
import cz.cvut.fel.zan_diepoond.R

/**
 * Zobrazení hodnocení 0-5 hvězd.
 *
 * @param rating aktuální hodnocení 0-5
 * @param onRatingChange volitelný callback při kliku - pokud null, read-only
 * @param starSize velikost jedné hvězdy
 * @param modifier Compose modifier
 */
@Composable
fun StarRating(
    rating: Int,
    modifier: Modifier = Modifier,
    onRatingChange: ((Int) -> Unit)? = null,
    starSize: androidx.compose.ui.unit.Dp = 24.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 1..5) {
            val filled = i <= rating
            val starModifier = if (onRatingChange != null) {
                Modifier
                    .size(starSize)
                    .clickable {
                        // Klik na hvězdu, kterou už máme aktivní = zruš hodnocení
                        onRatingChange(if (rating == i) i - 1 else i)
                    }
            } else {
                Modifier.size(starSize)
            }

            Icon(
                imageVector = if (filled) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = stringResource(R.string.cd_star, i),
                tint = if (filled) StarYellow
                else MaterialTheme.colorScheme.outline,
                modifier = starModifier
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StarRatingReadOnlyPreview() {
    MovieWatchlistTheme {
        StarRating(rating = 3)
    }
}

@Preview(showBackground = true)
@Composable
private fun StarRatingInteractivePreview() {
    MovieWatchlistTheme {
        StarRating(
            rating = 4,
            onRatingChange = { /* edit not handled in preview */ }
        )
    }
}