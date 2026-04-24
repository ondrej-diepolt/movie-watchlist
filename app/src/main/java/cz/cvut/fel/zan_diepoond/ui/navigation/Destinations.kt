package cz.cvut.fel.zan_diepoond.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import cz.cvut.fel.zan_diepoond.R

/**
 * Definice navigačních destinací aplikace.
 * Routes jsou string identifikátory jednotlivých obrazovek.
 */
object Destinations {
    const val HOME = "home"
    const val WATCHLIST = "watchlist"
    const val DISCOVER = "discover"
    const val SETTINGS = "settings"

    // Movie Detail - obrazovka s argumentem movieId
    const val MOVIE_DETAIL_ROUTE = "movie_detail"
    const val MOVIE_ID_ARG = "movieId"
    const val MOVIE_DETAIL = "$MOVIE_DETAIL_ROUTE/{$MOVIE_ID_ARG}"

    /**
     * Vytvoří konkrétní route pro Movie Detail s daným ID.
     * Použití: navController.navigate(Destinations.movieDetail(123))
     */
    fun movieDetail(movieId: Int): String = "$MOVIE_DETAIL_ROUTE/$movieId"
}

/**
 * Položky bottom navigation baru.
 * Každá odpovídá jedné top-level destinaci.
 *
 * @param route navigační route (viz Destinations)
 * @param icon ikona z Material Icons
 * @param labelRes string resource ID pro label (přeloží se v AppRoot přes stringResource)
 */
enum class BottomTab(
    val route: String,
    val icon: ImageVector,
    @param:StringRes val labelRes: Int
) {
    HOME(Destinations.HOME, Icons.Outlined.Home, R.string.tab_home),
    WATCHLIST(Destinations.WATCHLIST, Icons.Outlined.Bookmarks, R.string.tab_watchlist),
    DISCOVER(Destinations.DISCOVER, Icons.Outlined.Explore, R.string.tab_discover),
    SETTINGS(Destinations.SETTINGS, Icons.Outlined.Settings, R.string.tab_settings);

    companion object {
        /**
         * Pomocná funkce: zjistí, který tab odpovídá aktuální route.
         * Vrací null, pokud aktuální route není top-level
         */
        fun fromRoute(route: String?): BottomTab? =
            entries.firstOrNull { it.route == route }
    }
}