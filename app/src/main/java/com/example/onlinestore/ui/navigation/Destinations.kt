
package com.example.onlinestore.ui.navigation

sealed class Destination(val route: String, val title: String?, val visibleBottomBar:Boolean = true) {

    object Home : Destination("home", "Витирина")

    object Catalog : Destination("catalog","Каталог")
    object Cart : Destination("cart", "Корзина")
    object Profile : Destination("profile", "Профиль")

    // Detail Screens (without BottomBar)
    object ProductDetail : Destination("product/{productId}", "Товар") {
        fun createRoute(productId: String) = "product/$productId"
    }
    object CreateOrder: Destination(route = "create_order", title = "Оформление заказа")
    object EditProfile : Destination("edit_profile", "Редактировать профиль")
    object Orders : Destination("orders", "Заказы")
    object Favorites : Destination("favorites", "Избранное")
    // Auth
    object Login : Destination("login", "Вход", false)
    object Register : Destination("register", "Регистрация", false)
}