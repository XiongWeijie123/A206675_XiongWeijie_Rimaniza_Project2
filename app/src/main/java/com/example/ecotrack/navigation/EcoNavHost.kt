package com.example.ecotrack.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ecotrack.ui.screens.CommunityScreen
import com.example.ecotrack.ui.screens.EntriesScreen
import com.example.ecotrack.ui.screens.EntryDetailScreen
import com.example.ecotrack.ui.screens.GoalsScreen
import com.example.ecotrack.ui.screens.HomeScreen
import com.example.ecotrack.ui.screens.LogEntryScreen
import com.example.ecotrack.ui.screens.ProfileScreen
import com.example.ecotrack.ui.screens.StatsScreen
import com.example.ecotrack.ui.screens.WeatherScreen
import com.example.ecotrack.viewmodel.EcoViewModel

/**
 * Project 1 - the single place where routes are mapped to screens.
 *
 * Seven destinations, one ViewModel. The instance is created once in
 * [com.example.ecotrack.EcoTrackApp] and handed in here, so every destination
 * receives the *same* object - that is what makes the shared state work.
 *
 * Navigation graph:
 *
 *   home ──> log ──> entries ──> entry/{entryId}
 *     │        │        │
 *     ├──> stats ───────┘
 *     ├──> goals
 *     └──> profile
 */
@Composable
fun EcoNavHost(
    navController: NavHostController,
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    // Lab 5: observe the Room-backed list here, so the detail destination below
    // gets a fresh entryById() lookup when a row is inserted or deleted.
    val entries by viewModel.entries.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = EcoDestinations.HOME,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it / 12 })
        },
        exitTransition = { fadeOut(animationSpec = tween(160)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160), targetOffsetX = { it / 12 })
        }
    ) {
        // ---------- 1. Home menu ----------
        composable(route = EcoDestinations.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onLogAction = { navController.navigateToTopLevel(EcoDestinations.LOG) },
                onOpenHistory = { navController.navigateToTopLevel(EcoDestinations.ENTRIES) },
                onOpenStats = { navController.navigateToTopLevel(EcoDestinations.STATS) },
                onOpenGoals = { navController.navigate(EcoDestinations.GOALS) },
                onOpenProfile = { navController.navigateToTopLevel(EcoDestinations.PROFILE) },
                onOpenWeather = { navController.navigate(EcoDestinations.WEATHER) },
                onOpenCommunity = { navController.navigate(EcoDestinations.COMMUNITY) },
                onEntryClick = { entryId ->
                    navController.navigate(EcoDestinations.entryDetail(entryId))
                }
            )
        }

        // ---------- 2. Form input ----------
        composable(route = EcoDestinations.LOG) {
            LogEntryScreen(
                viewModel = viewModel,
                // Saving jumps straight to the list so the new item is visible
                // on another screen, which is the point of the ViewModel.
                // restoreState = false: open the list at its root instead of
                // restoring whichever entry detail was open before.
                onOpenHistory = {
                    navController.navigateToTopLevel(
                        route = EcoDestinations.ENTRIES,
                        restoreState = false
                    )
                }
            )
        }

        // ---------- 3. Summary list ----------
        composable(route = EcoDestinations.ENTRIES) {
            EntriesScreen(
                viewModel = viewModel,
                onEntryClick = { entryId ->
                    navController.navigate(EcoDestinations.entryDetail(entryId))
                },
                onLogAction = { navController.navigateToTopLevel(EcoDestinations.LOG) }
            )
        }

        // ---------- 4. Item detail (the only route with an argument) ----------
        composable(
            route = EcoDestinations.ENTRY_DETAIL,
            arguments = listOf(
                navArgument(EcoDestinations.ENTRY_ID_ARG) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments
                ?.getInt(EcoDestinations.ENTRY_ID_ARG)
                ?: -1

            EntryDetailScreen(
                entry = entries.firstOrNull { entry -> entry.id == entryId },
                entryId = entryId,
                todayTotalLitres = viewModel.totalLitres,
                onBack = { navController.popBackStack() },
                onDelete = { id ->
                    viewModel.deleteEntry(id)
                    navController.popBackStack()
                },
                onLogAnother = { navController.navigateToTopLevel(EcoDestinations.LOG) }
            )
        }

        // ---------- 5. Calculation ----------
        composable(route = EcoDestinations.STATS) {
            StatsScreen(
                viewModel = viewModel,
                onOpenGoals = { navController.navigate(EcoDestinations.GOALS) },
                onOpenHistory = { navController.navigateToTopLevel(EcoDestinations.ENTRIES) },
                onLogAction = { navController.navigateToTopLevel(EcoDestinations.LOG) }
            )
        }

        // ---------- 6. Editable goal ----------
        composable(route = EcoDestinations.GOALS) {
            GoalsScreen(
                viewModel = viewModel,
                onSaved = { navController.popBackStack() }
            )
        }

        // ---------- 7. Profile ----------
        composable(route = EcoDestinations.PROFILE) {
            ProfileScreen(viewModel = viewModel)
        }

        // ---------- 8. Live & Location (Project 2: GPS + Open-Meteo API) ----------
        composable(route = EcoDestinations.WEATHER) {
            WeatherScreen(viewModel = viewModel)
        }

        // ---------- 9. Community Water Bank (Project 2: Firestore) ----------
        composable(route = EcoDestinations.COMMUNITY) {
            CommunityScreen(viewModel = viewModel)
        }
    }
}

/**
 * Tab switching that keeps the back stack sane: only one copy of each tab on
 * the stack, the graph start stays at the bottom, and each tab remembers its
 * own scroll position and state.
 *
 * @param restoreState true for a normal tab tap (you return where you left off).
 *   Pass false when a screen sends the user somewhere *because something
 *   changed* - after saving an entry we want the fresh list at its root, not the
 *   detail screen the user happened to be on five minutes ago.
 */
fun NavHostController.navigateToTopLevel(route: String, restoreState: Boolean = true) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = restoreState }
        launchSingleTop = true
        this.restoreState = restoreState
    }
}
