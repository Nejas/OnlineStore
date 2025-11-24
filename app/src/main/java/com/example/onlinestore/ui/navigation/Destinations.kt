
package com.example.onlinestore.ui.navigation

sealed class Destination(val route: String) {
    // Main Tabs (with BottomBar)
    object Home : Destination("home")
    object Catalog : Destination("catalog")
    object Cart : Destination("cart")
    object Profile : Destination("profile")

    // Detail Screens (without BottomBar)
    object ProductDetail : Destination("product/{productId}") {
        fun createRoute(productId: String) = "product/$productId"
    }
    object Checkout : Destination("checkout")
    object EditProfile : Destination("edit_profile")
    object Orders : Destination("orders")
    object Favorites : Destination("favorites")

    // Auth
    object Login : Destination("login")
    object Register : Destination("register")
}