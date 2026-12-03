package com.discovertunisia.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch

object Routes {
    const val DISCOVER = "discover"
    const val FAVORITES = "favorites"
    const val ITINERARIES = "itineraries"
    const val SITE = "site/{id}"
    const val MAP = "map?ids={ids}&line={line}"
    const val ITINERARY = "itinerary/{id}"

    fun site(id: Long) = "site/$id"
    fun itinerary(id: Long) = "itinerary/$id"
    fun map(ids: List<Long>, line: Boolean = false) = "map?ids=${ids.joinToString(",")}&line=$line"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.DISCOVER, "Découvrir", Icons.Default.Home),
    Tab(Routes.FAVORITES, "Favoris", Icons.Default.Favorite),
    Tab(Routes.ITINERARIES, "Itinéraires", Icons.AutoMirrored.Filled.List),
)

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val catalogVm: CatalogViewModel = viewModel()
    val itineraryVm: ItineraryViewModel = viewModel()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = tabs.any { tab -> destination?.hierarchy?.any { it.route == tab.route } == true }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar, modifier = if (showBottomBar) Modifier else Modifier.navigationBarsPadding())
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { it.route == tab.route } == true,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(bottom = if (showBottomBar) inner.calculateBottomPadding() else 0.dp)) {
            NavHost(navController = navController, startDestination = Routes.DISCOVER) {
                composable(Routes.DISCOVER) {
                    DiscoverScreen(catalogVm) { navController.navigate(Routes.site(it)) }
                }
                composable(Routes.FAVORITES) {
                    FavoritesScreen(catalogVm) { navController.navigate(Routes.site(it)) }
                }
                composable(Routes.ITINERARIES) {
                    ItinerariesScreen(
                        vm = itineraryVm,
                        onOpenItinerary = { navController.navigate(Routes.itinerary(it)) },
                        onMessage = showMessage,
                    )
                }
                composable(Routes.SITE, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    DetailScreen(
                        siteId = entry.arguments?.getLong("id") ?: -1L,
                        catalogVm = catalogVm,
                        itineraryVm = itineraryVm,
                        onBack = { navController.popBackStack() },
                        onShowMap = { navController.navigate(Routes.map(listOf(it))) },
                        onMessage = showMessage,
                    )
                }
                composable(
                    Routes.MAP,
                    arguments = listOf(
                        navArgument("ids") { type = NavType.StringType; defaultValue = "" },
                        navArgument("line") { type = NavType.BoolType; defaultValue = false },
                    ),
                ) { entry ->
                    val ids = (entry.arguments?.getString("ids") ?: "")
                        .split(",").mapNotNull { it.toLongOrNull() }
                    MapScreen(
                        siteIds = ids,
                        drawLine = entry.arguments?.getBoolean("line") ?: false,
                        catalogVm = catalogVm,
                        onBack = { navController.popBackStack() },
                        onMessage = showMessage,
                    )
                }
                composable(Routes.ITINERARY, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    ItineraryDetailScreen(
                        itineraryId = entry.arguments?.getLong("id") ?: -1L,
                        vm = itineraryVm,
                        catalogVm = catalogVm,
                        onBack = { navController.popBackStack() },
                        onOpenSite = { navController.navigate(Routes.site(it)) },
                        onShowMap = { navController.navigate(Routes.map(it, line = true)) },
                        onMessage = showMessage,
                    )
                }
            }
        }
    }
}
