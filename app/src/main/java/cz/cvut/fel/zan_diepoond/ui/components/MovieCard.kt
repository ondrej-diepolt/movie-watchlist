package cz.cvut.fel.zan_diepoond.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.cvut.fel.zan_diepoond.ui.theme.MovieWatchlistTheme
import androidx.compose.ui.res.stringResource
import cz.cvut.fel.zan_diepoond.R

/**
 * Karta filmu pro seznamové zobrazení.
 *
 * Podporuje dva módy:
 * - Normal: jen onClick navigace na detail
 * - Selection mode: zobrazí checkbox, onClick toggluje výběr
 *
 * @param isSelected zda je karta aktuálně vybraná (zobrazí checkbox jako checked)
 * @param isSelectionMode zda je aktivní multi-select mode (zobrazí checkbox)
 */
@Composable
fun MovieCard(
    title: String,
    year: Int,
    posterPath: String?,
    rating: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (isSelected) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox v multi-select modu
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() }
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            PosterImage(
                posterPath = posterPath,
                contentDescription = stringResource(R.string.cd_poster_for, title),
                modifier = Modifier.size(width = 60.dp, height = 90.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = year.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (rating > 0) {
                    StarRating(rating = rating, starSize = 16.dp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MovieCardPreview() {
    MovieWatchlistTheme {
        MovieCard(
            title = "Inception",
            year = 2010,
            posterPath = null,
            rating = 4,
            onClick = {},
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MovieCardSelectedPreview() {
    MovieWatchlistTheme {
        MovieCard(
            title = "The Dark Knight",
            year = 2008,
            posterPath = null,
            rating = 5,
            onClick = {},
            isSelected = true,
            isSelectionMode = true,
            modifier = Modifier.padding(8.dp)
        )
    }
}