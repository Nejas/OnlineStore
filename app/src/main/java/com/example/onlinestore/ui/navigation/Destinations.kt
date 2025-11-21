package com.example.onlinestore.ui.navigation

sealed class Destination(val route: String) {
    // Auth Flow
    object Welcome : Destination("welcome")
    object Login : Destination("login")
    object Register : Destination("register")

    // Main Flow
    object Main : Destination("main")

    // Home
    object Home : Destination("home")

    // Catalog
    object Catalog : Destination("catalog")
    object Category : Destination("category/{categoryId}") {
        fun createRoute(categoryId: String) = "category/$categoryId"
    }

    // Products
    object ProductList : Destination("products/{categoryName}") {
        fun createRoute(categoryName: String) = "products/$categoryName"
    }
    object ProductDetail : Destination("product/{productId}") {
        fun createRoute(productId: String) = "product/$productId"
    }

    // Cart & Checkout
    object Cart : Destination("cart")
    object Checkout : Destination("checkout")

    // Orders
    object Orders : Destination("orders")
    object OrderDetail : Destination("order/{orderId}") {
        fun createRoute(orderId: String) = "order/$orderId"
    }
    object OrderTracking : Destination("order_tracking/{orderId}") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }

    // Profile
    object Profile : Destination("profile")
    object EditProfile : Destination("edit_profile")
    object Addresses : Destination("addresses")
    object Favorites : Destination("favorites")
    object Settings : Destination("settings")

    // Search
    object Search : Destination("search")
}