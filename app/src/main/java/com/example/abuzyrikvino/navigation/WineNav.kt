package com.example.abuzyrikvino.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class WineRoute(val route: String) {
    data object Home : WineRoute("home")
    data object Catalog : WineRoute("catalog")
    data object Favorites : WineRoute("favorites")
    data object Profile : WineRoute("profile")
    data object Detail : WineRoute("wine/{wineId}") {
        fun create(wineId: Int) = "wine/$wineId"
    }
    data object AddReview : WineRoute("wine/{wineId}/review") {
        fun create(wineId: Int) = "wine/$wineId/review"
    }
}

data class BottomDestination(
    val route: WineRoute,
    val label: String,
    val icon: ImageVector
)

val bottomDestinations = listOf(
    BottomDestination(WineRoute.Home, "Главная", Icons.Rounded.Home),
    BottomDestination(WineRoute.Catalog, "Каталог", Icons.Rounded.Search),
    BottomDestination(WineRoute.Favorites, "Избранное", Icons.Rounded.Favorite),
    BottomDestination(WineRoute.Profile, "Профиль", Icons.Rounded.Person)
)
