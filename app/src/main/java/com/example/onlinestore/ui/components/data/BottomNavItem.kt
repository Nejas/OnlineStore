package com.example.onlinestore.ui.components.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.onlinestore.ui.navigation.Destination

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val title: String
) {
    object Home : BottomNavItem(
        route = Destination.Home.route,
        icon = Icons.Default.Home,
        title = "Главная"
    )

    object Catalog : BottomNavItem(
        route = Destination.Catalog.route,
        icon = Icons.Default.Menu,
        title = "Каталог"
    )

    object Cart : BottomNavItem(
        route = Destination.Cart.route,
        icon = Icons.Default.ShoppingCart,
        title = "Корзина"
    )

    object Profile : BottomNavItem(
        route = Destination.Profile.route,
        icon = Icons.Default.AccountCircle,
        title = "Профиль"
    )

    companion object {
        val items = listOf(Home, Catalog, Cart, Profile)
    }
}