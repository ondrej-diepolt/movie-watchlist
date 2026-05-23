package cz.cvut.fel.zan_diepoond.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cz.cvut.fel.zan_diepoond.ui.screens.discover.DiscoverScreen
import cz.cvut.fel.zan_diepoond.ui.screens.home.HomeScreen
import cz.cvut.fel.zan_diepoond.ui.screens.settings.SettingsScreen
import cz.cvut.fel.zan_diepoond.ui.screens.watchlist.WatchlistScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import cz.cvut.fel.zan_diepoond.ui.screens.detail.MovieDetailScreen

/**
 * Core Composable aplikace. Obaluje celou UI.
 *
 * Struktura:
 * - Scaffold s bottom NavigationBar
 * - NavHost renderuje aktuální obrazovku
 */
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Zobrazíme bottom bar jen pokud jsme na top-level obrazovce
    val currentTab = BottomTab.fromRoute(currentRoute)

    Scaffold(
        bottomBar = {
            if (currentTab != null) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        // Pop backstack k rootu (Home), aby Back z každého
                                        // tabu vedl na Home, pak ukončil aplikaci.
                                        popUpTo(Destinations.HOME) {
                                            saveState = true
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Destinations.HOME) {
                HomeScreen()
            }
            composable(Destinations.WATCHLIST) {
                WatchlistScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(Destinations.movieDetail(movieId))
                    }
                )
            }

            composable(Destinations.DISCOVER) {
                DiscoverScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(Destinations.movieDetail(movieId))
                    }
                )
            }

            composable(Destinations.SETTINGS) { SettingsScreen() }

            composable(
                route = Destinations.MOVIE_DETAIL,
                arguments = listOf(navArgument(Destinations.MOVIE_ID_ARG) { type = NavType.IntType })
            ) {
                MovieDetailScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }

    }
}