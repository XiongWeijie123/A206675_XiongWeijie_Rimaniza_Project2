package com.example.ecotrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ecotrack.navigation.EcoDestinations
import com.example.ecotrack.navigation.EcoNavHost
import com.example.ecotrack.navigation.navigateToTopLevel
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// PROJECT 2 - ONE APP, NINE SCREENS, ONE VIEWMODEL
//
//   Scaffold
//    ├── topBar      EcoTrackTopBar on the 5 tabs (matric badge always visible)
//    │               EcoSubTopBar on the 2 pushed screens (back arrow + route)
//    ├── bottomBar   5 tabs -> navigateToTopLevel(route)
//    └── EcoNavHost  home / log / entries / entry/{id} / stats / goals / profile
//
// The ViewModel is created ONCE here with viewModel(). It is scoped to the
// Activity, so the same instance is handed to every destination.
// ===========================================================
@Composable
fun EcoTrackApp(
    viewModel: EcoViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = EcoDestinations.topLevel.any { route -> route == currentRoute }
    val detailEntryId = backStackEntry?.arguments?.getInt(EcoDestinations.ENTRY_ID_ARG) ?: 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (isTopLevel) {
                EcoTrackTopBar()
            } else {
                EcoSubTopBar(
                    title = "EcoTrack",
                    subtitle = when (currentRoute) {
                        EcoDestinations.GOALS -> "route: goals"
                        EcoDestinations.WEATHER -> "route: weather"
                        EcoDestinations.COMMUNITY -> "route: community"
                        else -> "route: entry/$detailEntryId"
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
                EcoTrackBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route -> navController.navigateToTopLevel(route) }
                )
            }
        }
    ) { innerPadding ->
        EcoNavHost(
            navController = navController,
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// -----------------------------------------------------------
// 1. TOP BAR (tabs) - the matric badge stays visible on every
//    tab, which is what the VSR asks the marker to look for.
// -----------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EcoTrackTopBar() {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "EcoTrack",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "PROJECT 2 \u00b7 SDG 12",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    text = "A206675",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// -----------------------------------------------------------
// 2. SUB TOP BAR (pushed screens) - shows the route it was
//    reached with, and a back arrow. No badge here: it would
//    fight with the back arrow, and the tab bar is hidden.
// -----------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EcoSubTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Text(
                    text = "\u2190",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// -----------------------------------------------------------
// 3. BOTTOM NAVIGATION - five tabs, each one a route.
//    navigateToTopLevel() keeps one copy per tab and remembers
//    each tab's state (saveState / restoreState).
// -----------------------------------------------------------
@Composable
private fun EcoTrackBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val items = listOf(
        Triple(EcoDestinations.HOME, "Home", "\uD83C\uDFE0"),
        Triple(EcoDestinations.LOG, "Log", "\uD83D\uDCA7"),
        Triple(EcoDestinations.ENTRIES, "History", "\uD83D\uDCCB"),
        Triple(EcoDestinations.STATS, "Stats", "\uD83D\uDCCA"),
        Triple(EcoDestinations.PROFILE, "Profile", "\uD83D\uDC64")
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        items.forEach { (route, label, emoji) ->
            val isSelected = currentRoute == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(route) },
                icon = {
                    if (isSelected) {
                        Text(text = emoji, fontSize = 18.sp)
                    } else {
                        // Unselected tabs keep Lab 3's quiet dot so the emoji
                        // only appears on the tab you are actually on.
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    shape = CircleShape
                                )
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
