package cz.cvut.fel.zan_diepoond.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Definice navigačních destinací aplikace.
 * Routes jsou string identifikátory jednotlivých obrazovek.
 */
object Destinations {
    const val HOME = "home"
    const val WATCHLIST = "watchlist"
    const val DISCOVER = "discover"
    const val SETTINGS = "settings"
}

/**
 * Položky bottom navigation baru.
 * Každá odpovídá jedné top-level destinaci.
 *
 * @param route navigační route (viz Destinations)
 * @param icon ikona z Material Icons
 * @param label text popisku pod ikonou
 */
enum class BottomTab(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    HOME(Destinations.HOME, Icons.Outlined.Home, "Home"),
    WATCHLIST(Destinations.WATCHLIST, Icons.Outlined.Bookmarks, "Watchlist"),
    DISCOVER(Destinations.DISCOVER, Icons.Outlined.Explore, "Discover"),
    SETTINGS(Destinations.SETTINGS, Icons.Outlined.Settings, "Settings");

    companion object {
        /**
         * Pomocná funkce: zjistí, který tab odpovídá aktuální route.
         * Vrací null, pokud aktuální route není top-level
         */
        fun fromRoute(route: String?): BottomTab? =
            entries.firstOrNull { it.route == route }
    }
}