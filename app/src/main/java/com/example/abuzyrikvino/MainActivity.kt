package com.example.abuzyrikvino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.abuzyrikvino.navigation.WineRoute
import com.example.abuzyrikvino.navigation.bottomDestinations
import com.example.abuzyrikvino.ui.screens.AddReviewScreen
import com.example.abuzyrikvino.ui.screens.CatalogScreen
import com.example.abuzyrikvino.ui.screens.FavoritesScreen
import com.example.abuzyrikvino.ui.screens.HomeScreen
import com.example.abuzyrikvino.ui.screens.ProfileScreen
import com.example.abuzyrikvino.ui.screens.WineDetailScreen
import com.example.abuzyrikvino.ui.theme.ABUZYRiKvinoTheme
import com.example.abuzyrikvino.viewmodel.WineViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ABUZYRiKvinoTheme {
                WineGuideApp()
            }
        }
    }
}

@Composable
private fun WineGuideApp(viewModel: WineViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                bottomDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route.route,
                        onClick = {
                            navController.navigate(destination.route.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { androidx.compose.material3.Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = WineRoute.Home.route) {
            composable(WineRoute.Home.route) {
                HomeScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onWineClick = { navController.navigate(WineRoute.Detail.create(it)) },
                    onCategoryClick = {
                        viewModel.selectCategory(it)
                        navController.navigate(WineRoute.Catalog.route)
                    }
                )
            }
            composable(WineRoute.Catalog.route) {
                CatalogScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onWineClick = { navController.navigate(WineRoute.Detail.create(it)) },
                    onRefresh = viewModel::refresh,
                    onSearch = viewModel::updateSearch,
                    onCategory = viewModel::selectCategory,
                    onCountry = viewModel::updateCountry,
                    onYear = viewModel::updateYear,
                    onPrice = viewModel::updatePrice,
                    onRating = viewModel::updateRating,
                    onResetFilters = viewModel::resetFilters
                )
            }
            composable(WineRoute.Favorites.route) {
                FavoritesScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onWineClick = { navController.navigate(WineRoute.Detail.create(it)) },
                    onRemove = viewModel::removeFavorite,
                    onRefresh = viewModel::refresh
                )
            }
            composable(WineRoute.Profile.route) {
                ProfileScreen(state, innerPadding, onWineClick = { navController.navigate(WineRoute.Detail.create(it)) })
            }
            composable(
                route = WineRoute.Detail.route,
                arguments = listOf(navArgument("wineId") { type = NavType.IntType })
            ) { entry ->
                val wineId = entry.arguments?.getInt("wineId") ?: return@composable
                val wine = state.wines.firstOrNull { it.id == wineId }
                LaunchedEffect(wineId) { viewModel.openWine(wineId) }
                WineDetailScreen(
                    wine = wine,
                    isFavorite = wineId in state.favoriteIds,
                    reviews = wine?.let { viewModel.reviewsFor(it) }.orEmpty(),
                    contentPadding = innerPadding,
                    onFavorite = { viewModel.toggleFavorite(wineId) },
                    onAddReview = { navController.navigate(WineRoute.AddReview.create(wineId)) }
                )
            }
            composable(
                route = WineRoute.AddReview.route,
                arguments = listOf(navArgument("wineId") { type = NavType.IntType })
            ) { entry ->
                val wineId = entry.arguments?.getInt("wineId") ?: return@composable
                val wine = state.wines.firstOrNull { it.id == wineId }
                AddReviewScreen(
                    wineName = wine?.name ?: "вине",
                    contentPadding = innerPadding,
                    onSubmit = { rating, text ->
                        viewModel.addReview(wineId, rating, text)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
